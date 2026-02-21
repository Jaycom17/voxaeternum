package com.jaycom.voiceplatform.infrastructure.output.persistence.mappers;

import org.mapstruct.Mapper;

import com.jaycom.voiceplatform.domain.models.VoiceAgent;
import com.jaycom.voiceplatform.infrastructure.output.persistence.entities.VoiceAgentEntity;

@Mapper(componentModel = "spring")
public interface VoiceAgentMapperDomPers {
    VoiceAgentEntity toEntity(VoiceAgent domain);

    VoiceAgent toDomain(VoiceAgentEntity entity);
}
