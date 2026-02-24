package com.jaycom.voiceplatform.infrastructure.input.websocket.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jaycom.voiceplatform.infrastructure.config.OpenAiProperties;

@Service
public class OpenAiTextToSpeechService implements TextToSpeechService {

    private final OpenAiProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public OpenAiTextToSpeechService(OpenAiProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                .build();
    }

    @Override
    public byte[] synthesizePcm16k(String text) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            return new byte[0];
        }

        try {
            TextToSpeechRequest requestBody = new TextToSpeechRequest(
                    properties.getTtsModel(),
                    properties.getTtsVoice(),
                    text,
                    properties.getTtsFormat());

            String payload = objectMapper.writeValueAsString(requestBody);
            String baseUrl = normalizeBaseUrl(properties.getBaseUrl());
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/audio/speech"))
                    .timeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                    .header("Authorization", "Bearer " + properties.getApiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return new byte[0];
            }

            return response.body();
        } catch (Exception ex) {
            return new byte[0];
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

    private record TextToSpeechRequest(
            String model,
            String voice,
            String input,
            String response_format) {
    }
}
