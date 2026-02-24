package com.jaycom.voiceplatform.infrastructure.input.websocket.handlers;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.BinaryWebSocketHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jaycom.voiceplatform.infrastructure.input.websocket.dto.AudioControlMessage;
import com.jaycom.voiceplatform.infrastructure.input.websocket.service.OpenAiChatService;
import com.jaycom.voiceplatform.infrastructure.input.websocket.service.SpeechToTextService;
import com.jaycom.voiceplatform.infrastructure.input.websocket.service.TextToSpeechService;

public class AudioCallWebSocketHandler extends BinaryWebSocketHandler {

    private static final int SAMPLE_RATE = 16000;
    private static final int CHANNELS = 1;
    private static final String ENCODING = "pcm16";
    private static final int MAX_AUDIO_BYTES = 5 * 1024 * 1024;
    private static final int TTS_MIN_CHARS = 40;
    private static final int TTS_MAX_CHARS = 200;
    private static final int MIN_AUDIO_MS = 800;
    private static final int SILENCE_TRIGGER_MS = 600;
    private static final int SILENCE_RMS_THRESHOLD = 250;

    private final ObjectMapper objectMapper;
    private final SpeechToTextService speechToTextService;
    private final TextToSpeechService textToSpeechService;
    private final OpenAiChatService chatService;
    private final Map<String, ByteArrayOutputStream> buffers = new ConcurrentHashMap<>();
    private final Map<String, String> callIds = new ConcurrentHashMap<>();
    private final Map<String, VadState> vadStates = new ConcurrentHashMap<>();

    public AudioCallWebSocketHandler(ObjectMapper objectMapper, SpeechToTextService speechToTextService,
            TextToSpeechService textToSpeechService, OpenAiChatService chatService) {
        this.objectMapper = objectMapper;
        this.speechToTextService = speechToTextService;
        this.textToSpeechService = textToSpeechService;
        this.chatService = chatService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        buffers.put(session.getId(), new ByteArrayOutputStream());
        callIds.put(session.getId(), extractCallId(session));
        vadStates.put(session.getId(), new VadState());
        sendJson(session, new FormatMessage("audio_format", SAMPLE_RATE, CHANNELS, ENCODING));
    }

    @Override
    protected void handleBinaryMessage(WebSocketSession session, BinaryMessage message) throws Exception {
        ByteArrayOutputStream buffer = buffers.get(session.getId());
        if (buffer == null) {
            return;
        }

        if (buffer.size() + message.getPayloadLength() > MAX_AUDIO_BYTES) {
            buffer.reset();
            sendJson(session, new ErrorMessage("audio_too_large", "Audio chunk limit exceeded."));
            return;
        }

        buffer.write(message.getPayload().array(), message.getPayload().position(), message.getPayloadLength());

        VadState vadState = vadStates.get(session.getId());
        if (vadState == null) {
            return;
        }

        int chunkDurationMs = chunkDurationMs(message.getPayloadLength());
        boolean speech = isSpeech(message.getPayload().array(), message.getPayload().position(),
                message.getPayloadLength());
        if (speech) {
            vadState.silenceMs = 0;
        } else {
            vadState.silenceMs += chunkDurationMs;
        }

        if (bufferDurationMs(buffer.size()) >= MIN_AUDIO_MS && vadState.silenceMs >= SILENCE_TRIGGER_MS) {
            vadState.silenceMs = 0;
            processAudioSafely(session);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String payload = message.getPayload();
        if (payload == null || payload.isBlank()) {
            return;
        }

        if ("END".equalsIgnoreCase(payload.trim())) {
            processAudioSafely(session);
            return;
        }

        AudioControlMessage control = null;
        try {
            control = objectMapper.readValue(payload, AudioControlMessage.class);
        } catch (Exception ex) {
            return;
        }

        if (control == null || control.getType() == null) {
            return;
        }

        String type = control.getType().trim().toLowerCase();
        if ("end".equals(type)) {
            processAudioSafely(session);
        } else if ("reset".equals(type)) {
            ByteArrayOutputStream buffer = buffers.get(session.getId());
            if (buffer != null) {
                buffer.reset();
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        buffers.remove(session.getId());
        callIds.remove(session.getId());
        vadStates.remove(session.getId());
    }

    private void processAudio(WebSocketSession session) throws Exception {
        ByteArrayOutputStream buffer = buffers.get(session.getId());
        if (buffer == null || buffer.size() == 0) {
            return;
        }

        byte[] pcmAudio = buffer.toByteArray();
        buffer.reset();

        String transcript = speechToTextService.transcribePcm16k(pcmAudio);
        if (transcript == null || transcript.isBlank()) {
            sendJson(session, new ErrorMessage("stt_failed", "Unable to transcribe audio."));
            return;
        }
        String callId = callIds.get(session.getId());
        sendJson(session, new TextEvent("transcript", callId, transcript, Instant.now().toString()));

        StringBuilder ttsBuffer = new StringBuilder();
        StringBuilder fullAssistant = new StringBuilder();
        int[] chunkIndex = new int[] { 0 };

        String assistantText = chatService.streamReply(transcript, delta -> {
            try {
                fullAssistant.append(delta);
                sendJson(session, new TextEvent("assistant_delta", callId, delta, Instant.now().toString()));
                ttsBuffer.append(delta);

                if (shouldFlushTts(ttsBuffer)) {
                    flushTtsChunk(session, callId, ttsBuffer, chunkIndex[0]++);
                }
            } catch (Exception ex) {
                sendError(session, "assistant_stream_failed", ex.getMessage());
            }
        });

        if (assistantText == null || assistantText.isBlank()) {
            sendError(session, "assistant_failed", "Unable to generate assistant response.");
            return;
        }

        if (ttsBuffer.length() > 0) {
            flushTtsChunk(session, callId, ttsBuffer, chunkIndex[0]++);
        }

        sendJson(session, new TextEvent("assistant_done", callId, fullAssistant.toString(),
                Instant.now().toString()));
    }

    private void sendJson(WebSocketSession session, Object payload) throws Exception {
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(payload)));
    }

    private record FormatMessage(String type, int sampleRate, int channels, String encoding) {
    }

    private record ErrorMessage(String type, String message) {
    }

    private record TextEvent(String type, String callId, String text, String timestamp) {
    }

    private record AudioChunkEvent(String type, String callId, int index, int charCount, String timestamp) {
    }

    private String extractCallId(WebSocketSession session) {
        if (session.getUri() == null) {
            return null;
        }
        String path = session.getUri().getPath();
        if (path == null) {
            return null;
        }
        int lastSlash = path.lastIndexOf('/');
        if (lastSlash < 0 || lastSlash == path.length() - 1) {
            return null;
        }
        return path.substring(lastSlash + 1);
    }

    private int chunkDurationMs(int byteLength) {
        int bytesPerMs = (SAMPLE_RATE * CHANNELS * 2) / 1000;
        if (bytesPerMs == 0) {
            return 0;
        }
        return Math.max(1, byteLength / bytesPerMs);
    }

    private int bufferDurationMs(int byteLength) {
        return chunkDurationMs(byteLength);
    }

    private boolean isSpeech(byte[] data, int offset, int length) {
        if (length <= 1) {
            return false;
        }

        long sumSquares = 0;
        int sampleCount = 0;
        for (int i = offset; i + 1 < offset + length; i += 2) {
            int sample = (data[i + 1] << 8) | (data[i] & 0xFF);
            sumSquares += (long) sample * sample;
            sampleCount++;
        }

        if (sampleCount == 0) {
            return false;
        }

        double rms = Math.sqrt(sumSquares / (double) sampleCount);
        return rms >= SILENCE_RMS_THRESHOLD;
    }

    private void processAudioSafely(WebSocketSession session) {
        try {
            processAudio(session);
        } catch (Exception ex) {
            sendError(session, "processing_failed", ex.getMessage());
        }
    }

    private boolean shouldFlushTts(StringBuilder buffer) {
        if (buffer.length() >= TTS_MAX_CHARS) {
            return true;
        }
        int endIndex = lastSentenceEndIndex(buffer);
        return endIndex >= TTS_MIN_CHARS;
    }

    private int lastSentenceEndIndex(StringBuilder buffer) {
        for (int i = buffer.length() - 1; i >= 0; i--) {
            char ch = buffer.charAt(i);
            if (ch == '.' || ch == '!' || ch == '?' || ch == '\n') {
                return i;
            }
        }
        return -1;
    }

    private void flushTtsChunk(WebSocketSession session, String callId, StringBuilder buffer, int index)
            throws Exception {
        String chunkText = extractChunkText(buffer);
        if (chunkText.isBlank()) {
            return;
        }

        byte[] assistantAudio = textToSpeechService.synthesizePcm16k(chunkText);
        if (assistantAudio.length == 0) {
            return;
        }

        sendJson(session, new AudioChunkEvent("audio_chunk", callId, index, chunkText.length(),
                Instant.now().toString()));
        session.sendMessage(new BinaryMessage(assistantAudio));
    }

    private String extractChunkText(StringBuilder buffer) {
        int endIndex = lastSentenceEndIndex(buffer);
        if (endIndex < TTS_MIN_CHARS) {
            endIndex = Math.min(buffer.length(), TTS_MAX_CHARS) - 1;
        }
        if (endIndex < 0) {
            return "";
        }

        String chunk = buffer.substring(0, endIndex + 1).trim();
        buffer.delete(0, endIndex + 1);
        return chunk;
    }

    private void sendError(WebSocketSession session, String type, String message) {
        try {
            sendJson(session, new ErrorMessage(type, message));
        } catch (Exception ex) {
            // Ignore secondary failure while reporting an error.
        }
    }

    private static final class VadState {
        private int silenceMs;
    }
}
