package com.jaycom.voiceplatform.infrastructure.input.restAPI.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.jaycom.voiceplatform.domain.models.CallSession;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.requestDTO.CallSessionReqDTO;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.responseDTO.CallSessionResDTO;


@Mapper(componentModel = "spring")
public interface CallSessionMapperDomRest {

    @Mapping(source = "voiceAgent.id", target = "voiceAgentId")
    CallSessionResDTO toResDTO(CallSession domain);

    @Mapping(source = "voiceAgentId", target = "voiceAgent.id")
    CallSession toDomain(CallSessionReqDTO request);
}
