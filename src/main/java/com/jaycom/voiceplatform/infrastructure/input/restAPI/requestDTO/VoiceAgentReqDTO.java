package com.jaycom.voiceplatform.infrastructure.input.restAPI.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VoiceAgentReqDTO {
    private String name;
    private String systemPrompt;
    private String voiceId;
    private String firstMessage;
    private String language;
}
