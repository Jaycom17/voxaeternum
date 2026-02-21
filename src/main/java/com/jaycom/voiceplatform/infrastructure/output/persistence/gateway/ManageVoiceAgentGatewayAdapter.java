package com.jaycom.voiceplatform.infrastructure.output.persistence.gateway;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.jaycom.voiceplatform.application.output.ManageVoiceAgentGatewayPort;
import com.jaycom.voiceplatform.domain.models.VoiceAgent;
import com.jaycom.voiceplatform.infrastructure.output.persistence.mappers.VoiceAgentMapperDomPers;
import com.jaycom.voiceplatform.infrastructure.output.persistence.repositories.VoiceAgentRepository;

@Service
public class ManageVoiceAgentGatewayAdapter implements ManageVoiceAgentGatewayPort {
    private final VoiceAgentRepository objVoiceAgentRepository;
    private final VoiceAgentMapperDomPers objVoiceAgentMapperDomPers;

    public ManageVoiceAgentGatewayAdapter(VoiceAgentRepository objVoiceAgentRepository,
            VoiceAgentMapperDomPers objVoiceAgentMapperDomPers) {
        this.objVoiceAgentRepository = objVoiceAgentRepository;
        this.objVoiceAgentMapperDomPers = objVoiceAgentMapperDomPers;
    }

    @Override
    public List<VoiceAgent> findAll() {
        return objVoiceAgentRepository.findAll().stream()
                .map(objVoiceAgentMapperDomPers::toDomain)
                .toList();
    }

    @Override
    public Optional<VoiceAgent> findById(String agentId) {
        return objVoiceAgentRepository.findById(agentId)
                .map(objVoiceAgentMapperDomPers::toDomain);
    }

    @Override
    public VoiceAgent save(VoiceAgent voiceAgent) {
        var objVoiceAgentEntity = objVoiceAgentMapperDomPers.toEntity(voiceAgent);
        var objVoiceAgentEntitySaved = objVoiceAgentRepository.save(objVoiceAgentEntity);
        return objVoiceAgentMapperDomPers.toDomain(objVoiceAgentEntitySaved);
    }

    @Override
    public void deleteById(String agentId) {
        objVoiceAgentRepository.deleteById(agentId);
    }

    @Override
    public boolean existsById(String agentId) {
        return objVoiceAgentRepository.existsById(agentId);
    }
}
