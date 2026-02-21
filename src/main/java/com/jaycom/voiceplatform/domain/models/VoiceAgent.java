package com.jaycom.voiceplatform.domain.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VoiceAgent {
    private String id;

    private String name;

    private String systemPrompt;

    private String voiceId;

    private String firstMessage;

    private String language;
    
    private List<CallSession> callSessions;
}
