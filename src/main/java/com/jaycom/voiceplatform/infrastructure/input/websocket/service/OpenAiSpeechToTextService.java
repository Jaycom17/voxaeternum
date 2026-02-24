package com.jaycom.voiceplatform.infrastructure.input.websocket.service;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.Duration;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.jaycom.voiceplatform.infrastructure.config.OpenAiProperties;

@Service
public class OpenAiSpeechToTextService implements SpeechToTextService {

    private static final int SAMPLE_RATE = 16000;
    private static final int CHANNELS = 1;
    private static final int BITS_PER_SAMPLE = 16;

    private final OpenAiProperties properties;
    private final HttpClient httpClient;

    public OpenAiSpeechToTextService(OpenAiProperties properties) {
        this.properties = properties;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                .build();
    }

    @Override
    public String transcribePcm16k(byte[] pcmData) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            return "STT is not configured. Set OPENAI_API_KEY.";
        }

        try {
            byte[] wavData = toWav(pcmData);
            String boundary = "----VoicePlatformBoundary" + UUID.randomUUID();
            ByteArrayOutputStream body = new ByteArrayOutputStream();

            writeFormField(body, boundary, "model", properties.getSttModel());
            writeFormField(body, boundary, "response_format", "text");
            writeFileField(body, boundary, "file", "audio.wav", "audio/wav", wavData);

            body.write(("--" + boundary + "--\r\n").getBytes());

            String baseUrl = normalizeBaseUrl(properties.getBaseUrl());
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/audio/transcriptions"))
                    .timeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                    .header("Authorization", "Bearer " + properties.getApiKey())
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return "";
            }

            return response.body().trim();
        } catch (Exception ex) {
            return "";
        }
    }

    private String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            return "https://api.openai.com/v1";
        }
        if (baseUrl.endsWith("/")) {
            return baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl;
    }

    private void writeFormField(ByteArrayOutputStream body, String boundary, String name, String value)
            throws Exception {
        body.write(("--" + boundary + "\r\n").getBytes());
        body.write(("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n").getBytes());
        body.write((value + "\r\n").getBytes());
    }

    private void writeFileField(ByteArrayOutputStream body, String boundary, String name, String filename,
            String contentType, byte[] data) throws Exception {
        body.write(("--" + boundary + "\r\n").getBytes());
        body.write(("Content-Disposition: form-data; name=\"" + name + "\"; filename=\"" + filename
                + "\"\r\n").getBytes());
        body.write(("Content-Type: " + contentType + "\r\n\r\n").getBytes());
        body.write(data);
        body.write("\r\n".getBytes());
    }

    private byte[] toWav(byte[] pcmData) {
        int byteRate = SAMPLE_RATE * CHANNELS * BITS_PER_SAMPLE / 8;
        int blockAlign = CHANNELS * BITS_PER_SAMPLE / 8;
        int subchunk2Size = pcmData.length;
        int chunkSize = 36 + subchunk2Size;

        ByteBuffer buffer = ByteBuffer.allocate(44 + pcmData.length).order(ByteOrder.LITTLE_ENDIAN);
        buffer.put("RIFF".getBytes());
        buffer.putInt(chunkSize);
        buffer.put("WAVE".getBytes());
        buffer.put("fmt ".getBytes());
        buffer.putInt(16);
        buffer.putShort((short) 1);
        buffer.putShort((short) CHANNELS);
        buffer.putInt(SAMPLE_RATE);
        buffer.putInt(byteRate);
        buffer.putShort((short) blockAlign);
        buffer.putShort((short) BITS_PER_SAMPLE);
        buffer.put("data".getBytes());
        buffer.putInt(subchunk2Size);
        buffer.put(pcmData);

        return buffer.array();
    }
}
