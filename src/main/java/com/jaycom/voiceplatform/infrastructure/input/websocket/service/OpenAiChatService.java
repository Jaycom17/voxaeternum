package com.jaycom.voiceplatform.infrastructure.input.websocket.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jaycom.voiceplatform.infrastructure.config.OpenAiProperties;

@Service
public class OpenAiChatService {

    private final OpenAiProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public OpenAiChatService(OpenAiProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                .build();
    }

    public String generateReply(String userMessage) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            return "AI is not configured. Set OPENAI_API_KEY.";
        }

        try {
            OpenAiChatRequest requestBody = new OpenAiChatRequest(
                    properties.getModel(),
                    List.of(
                            new OpenAiMessage("system", properties.getSystemPrompt()),
                            new OpenAiMessage("user", userMessage)),
                    properties.getTemperature(),
                    false);

            String payload = objectMapper.writeValueAsString(requestBody);
            String baseUrl = normalizeBaseUrl(properties.getBaseUrl());
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/chat/completions"))
                    .timeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                    .header("Authorization", "Bearer " + properties.getApiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return "AI request failed with status " + response.statusCode() + ".";
            }

            OpenAiChatResponse chatResponse = objectMapper.readValue(response.body(), OpenAiChatResponse.class);
            if (chatResponse == null || chatResponse.choices == null || chatResponse.choices.isEmpty()) {
                return "AI response was empty.";
            }

            OpenAiMessage message = chatResponse.choices.get(0).message;
            if (message == null || message.content == null || message.content.isBlank()) {
                return "AI response had no content.";
            }

            return message.content.trim();
        } catch (Exception ex) {
            return "AI request failed: " + ex.getMessage();
        }
    }

    public String streamReply(String userMessage, Consumer<String> onDelta) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            return null;
        }

        try {
            OpenAiChatRequest requestBody = new OpenAiChatRequest(
                    properties.getModel(),
                    List.of(
                            new OpenAiMessage("system", properties.getSystemPrompt()),
                            new OpenAiMessage("user", userMessage)),
                    properties.getTemperature(),
                    true);

            String payload = objectMapper.writeValueAsString(requestBody);
            String baseUrl = normalizeBaseUrl(properties.getBaseUrl());
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/chat/completions"))
                    .timeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                    .header("Authorization", "Bearer " + properties.getApiKey())
                    .header("Content-Type", "application/json")
                    .header("Accept", "text/event-stream")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<java.io.InputStream> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return null;
            }

            StringBuilder fullText = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(response.body(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    if (!line.startsWith("data:")) {
                        continue;
                    }

                    String data = line.substring(5).trim();
                    if ("[DONE]".equals(data)) {
                        break;
                    }

                    OpenAiChatStreamResponse streamResponse = objectMapper.readValue(data,
                            OpenAiChatStreamResponse.class);
                    if (streamResponse == null || streamResponse.choices == null
                            || streamResponse.choices.isEmpty()) {
                        continue;
                    }

                    OpenAiChatStreamDelta delta = streamResponse.choices.get(0).delta;
                    if (delta == null || delta.content == null || delta.content.isEmpty()) {
                        continue;
                    }

                    fullText.append(delta.content);
                    if (onDelta != null) {
                        onDelta.accept(delta.content);
                    }
                }
            }

            return fullText.toString();
        } catch (Exception ex) {
            return null;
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

    private record OpenAiChatRequest(
            String model,
            List<OpenAiMessage> messages,
            double temperature,
            boolean stream) {
    }

    private record OpenAiMessage(
            String role,
            String content) {
    }

    private record OpenAiChatResponse(
            List<OpenAiChoice> choices) {
    }

    private record OpenAiChoice(
            @JsonProperty("message") OpenAiMessage message) {
    }

        private record OpenAiChatStreamResponse(
            List<OpenAiChatStreamChoice> choices) {
        }

        private record OpenAiChatStreamChoice(
            @JsonProperty("delta") OpenAiChatStreamDelta delta) {
        }

        private record OpenAiChatStreamDelta(
            @JsonProperty("content") String content) {
        }
}
