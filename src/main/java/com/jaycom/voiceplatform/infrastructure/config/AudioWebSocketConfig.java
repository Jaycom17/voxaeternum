package com.jaycom.voiceplatform.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jaycom.voiceplatform.infrastructure.input.websocket.handlers.AudioCallWebSocketHandler;
import com.jaycom.voiceplatform.infrastructure.input.websocket.service.OpenAiChatService;
import com.jaycom.voiceplatform.infrastructure.input.websocket.service.SpeechToTextService;
import com.jaycom.voiceplatform.infrastructure.input.websocket.service.TextToSpeechService;

@Configuration
@EnableWebSocket
public class AudioWebSocketConfig implements WebSocketConfigurer {

    private final ObjectMapper objectMapper;
    private final SpeechToTextService speechToTextService;
    private final TextToSpeechService textToSpeechService;
    private final OpenAiChatService chatService;

    public AudioWebSocketConfig(ObjectMapper objectMapper, SpeechToTextService speechToTextService,
            TextToSpeechService textToSpeechService, OpenAiChatService chatService) {
        this.objectMapper = objectMapper;
        this.speechToTextService = speechToTextService;
        this.textToSpeechService = textToSpeechService;
        this.chatService = chatService;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(audioCallWebSocketHandler(), "/ws-audio/calls/{callId}")
                .setAllowedOriginPatterns("*");
    }

    @Bean
    public AudioCallWebSocketHandler audioCallWebSocketHandler() {
        return new AudioCallWebSocketHandler(objectMapper, speechToTextService, textToSpeechService, chatService);
    }
}
