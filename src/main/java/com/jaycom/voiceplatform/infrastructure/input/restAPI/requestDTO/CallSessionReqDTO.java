package com.jaycom.voiceplatform.infrastructure.input.restAPI.requestDTO;

import com.jaycom.voiceplatform.domain.models.ChannelType;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CallSessionReqDTO {
    
    @NotNull(message = "Channel type is required")
    private ChannelType channelType;
    
    private String phoneNumber;

    private String voiceAgentId;
}
