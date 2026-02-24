package com.jaycom.voiceplatform.infrastructure.input.websocket.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageRes {
    private String callId;
    private String role;
    private String eventType;
    private String message;
    private Instant timestamp;
}
