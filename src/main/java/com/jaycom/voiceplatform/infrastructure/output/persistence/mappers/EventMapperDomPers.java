package com.jaycom.voiceplatform.infrastructure.output.persistence.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.jaycom.voiceplatform.domain.models.Event;
import com.jaycom.voiceplatform.infrastructure.output.persistence.entities.EventEntity;

@Mapper(componentModel = "spring")
public interface EventMapperDomPers {
    
    EventEntity toEntity(Event domain);

    @Mapping(target = "callSession", ignore = true)
    Event toDomain(EventEntity entity);
}
