package com.jaycom.voiceplatform.infrastructure.input.restAPI.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VoiceAgentDetailResDTO {
    private String id;
    private String name;
    private String systemPrompt;
    private String voiceId;
    private String firstMessage;
    private String language;
}
