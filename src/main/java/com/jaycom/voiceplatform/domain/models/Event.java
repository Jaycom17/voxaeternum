package com.jaycom.voiceplatform.domain.models;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class Event {
    private String id;

    private EventType type;

    private String payload;

    private String createdBy;

    private Instant createdAt;

    private CallSession callSession;
}
