package com.jaycom.voiceplatform.application.input;

import java.util.List;

import com.jaycom.voiceplatform.domain.models.VoiceAgent;

public interface ManageVoiceAgentUCPort {

    VoiceAgent createVoiceAgent(VoiceAgent voiceAgent);

    List<VoiceAgent> getAllVoiceAgents();

    VoiceAgent getVoiceAgentById(String agentId);

    VoiceAgent updateVoiceAgent(String agentId, VoiceAgent voiceAgent);

    void deleteVoiceAgent(String agentId);
}
