package com.jaycom.voiceplatform.infrastructure.output.persistence.gateway;

import org.springframework.stereotype.Service;

import com.jaycom.voiceplatform.application.output.ManageCallSessionGatewayPort;
import com.jaycom.voiceplatform.domain.models.CallSession;
import com.jaycom.voiceplatform.infrastructure.output.persistence.mappers.CallSessionMapperDomPers;
import com.jaycom.voiceplatform.infrastructure.output.persistence.repositories.CallSessionRepository;

@Service
public class ManageCallSessionGatewayAdapter implements ManageCallSessionGatewayPort{
    private final CallSessionRepository objCallSessionRepository;
    private final CallSessionMapperDomPers objCallSessionMapperDomPersImpl;

    public ManageCallSessionGatewayAdapter(CallSessionRepository objCallSessionRepository,
            CallSessionMapperDomPers objCallSessionMapperDomPersImpl) {
        this.objCallSessionRepository = objCallSessionRepository;
        this.objCallSessionMapperDomPersImpl = objCallSessionMapperDomPersImpl;
    }

    @Override
    public CallSession createCallSession(CallSession callSession) {
        var objCallSessionEntity = objCallSessionMapperDomPersImpl.toEntity(callSession);

        System.out.println("objCallSessionEntity: " + objCallSessionEntity.getChannelType());

        var objCallSessionEntitySaved = objCallSessionRepository.save(objCallSessionEntity);
        
        return objCallSessionMapperDomPersImpl.toDomain(objCallSessionEntitySaved);
    }
    
}
