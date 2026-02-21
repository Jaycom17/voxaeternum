package com.jaycom.voiceplatform.infrastructure.input.restAPI.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VoiceAgentResDTO {
    private String id;
    private String name;
    private String voiceId;
    private String language;
}
