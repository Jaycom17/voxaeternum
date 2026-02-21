package com.jaycom.voiceplatform.infrastructure.input.restAPI.responseDTO;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CallSessionResDTO {
    private String id;

    private String phoneNumber;

    private String status;

    private Instant createdAt;

    private Instant endedAt;

    private String voiceAgentId;
}
