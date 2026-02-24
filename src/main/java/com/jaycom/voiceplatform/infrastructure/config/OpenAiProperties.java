package com.jaycom.voiceplatform.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
@ConfigurationProperties(prefix = "openai")
@Getter
@Setter
public class OpenAiProperties {
    private String apiKey;
    private String baseUrl;
    private String model;
    private String systemPrompt;
    private double temperature = 0.3;
    private int timeoutSeconds = 30;
    private String sttModel;
    private String ttsModel;
    private String ttsVoice;
    private String ttsFormat;
}
