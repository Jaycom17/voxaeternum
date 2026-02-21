package com.jaycom.voiceplatform.application.output;

import java.util.List;
import java.util.Optional;

import com.jaycom.voiceplatform.domain.models.VoiceAgent;

public interface ManageVoiceAgentGatewayPort {
    List<VoiceAgent> findAll();

    Optional<VoiceAgent> findById(String agentId);

    VoiceAgent save(VoiceAgent voiceAgent);

    void deleteById(String agentId);

    boolean existsById(String agentId);
}
