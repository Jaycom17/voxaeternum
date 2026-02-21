package com.jaycom.voiceplatform.infrastructure.output.persistence.mappers;

import org.mapstruct.Mapper;

import com.jaycom.voiceplatform.domain.models.CallSession;
import com.jaycom.voiceplatform.infrastructure.output.persistence.entities.CallSessionEntity;

@Mapper(componentModel = "spring")
public interface CallSessionMapperDomPers {
    CallSessionEntity toEntity(CallSession domain);

    CallSession toDomain(CallSessionEntity entity);
}
