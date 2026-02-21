package com.jaycom.voiceplatform.infrastructure.input.restAPI.mappers;

import org.mapstruct.Mapper;

import com.jaycom.voiceplatform.domain.models.VoiceAgent;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.responseDTO.VoiceAgentDetailResDTO;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.responseDTO.VoiceAgentResDTO;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.requestDTO.VoiceAgentReqDTO;

@Mapper(componentModel = "spring")
public interface VoiceAgentMapperDomRest {
    VoiceAgentResDTO toResDTO(VoiceAgent domain);

    VoiceAgentDetailResDTO toDetailResDTO(VoiceAgent domain);

    VoiceAgent toDomain(VoiceAgentReqDTO request);
}
