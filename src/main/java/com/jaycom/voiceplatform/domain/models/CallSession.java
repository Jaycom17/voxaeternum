package com.jaycom.voiceplatform.domain.models;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class CallSession {
    private String id;

    private String phoneNumber;

    private ChannelType channelType;
    
    private SessionStatus status;

    private Instant createdAt;

    private Instant endedAt;

    private VoiceAgent voiceAgent;
}
