package com.jaycom.voiceplatform.domain.useCases;

import java.util.List;

import com.jaycom.voiceplatform.application.input.ManageVoiceAgentUCPort;
import com.jaycom.voiceplatform.application.output.ErrorFormatter;
import com.jaycom.voiceplatform.application.output.ManageVoiceAgentGatewayPort;
import com.jaycom.voiceplatform.domain.models.VoiceAgent;

public class ManageVoiceAgentUCAdapter implements ManageVoiceAgentUCPort {

    private final ManageVoiceAgentGatewayPort objVoiceAgentGateway;
    private final ErrorFormatter objErrorFormatter;

    public ManageVoiceAgentUCAdapter(ManageVoiceAgentGatewayPort objVoiceAgentGateway,
            ErrorFormatter objErrorFormatter) {
        this.objVoiceAgentGateway = objVoiceAgentGateway;
        this.objErrorFormatter = objErrorFormatter;
    }

    @Override
    public List<VoiceAgent> getAllVoiceAgents() {
        return objVoiceAgentGateway.findAll();
    }

    @Override
    public VoiceAgent getVoiceAgentById(String agentId) {
        return objVoiceAgentGateway.findById(agentId)
                .orElseThrow(() -> {
                    objErrorFormatter.errorEntityNotExists("El agente solicitado no existe.");
                    return new IllegalStateException("Unreachable");
                });
    }

    @Override
    public VoiceAgent updateVoiceAgent(String agentId, VoiceAgent cmd) {
        VoiceAgent objVoiceAgent = objVoiceAgentGateway.findById(agentId)
                .orElseThrow(() -> {
                    objErrorFormatter.errorEntityNotExists("El agente solicitado no existe.");
                    return new IllegalStateException("Unreachable");
                });

        objVoiceAgent.setName(cmd.getName().trim());

        objVoiceAgent.setSystemPrompt(cmd.getSystemPrompt().trim());

        objVoiceAgent.setVoiceId(cmd.getVoiceId().trim());

        objVoiceAgent.setFirstMessage(cmd.getFirstMessage().trim());

        objVoiceAgent.setLanguage(cmd.getLanguage().trim());

        objErrorFormatter.internalError("Se debe proporcionar al menos un campo para actualizar el agente.");

        return objVoiceAgentGateway.save(objVoiceAgent);
    }

    @Override
    public void deleteVoiceAgent(String agentId) {
        if (!objVoiceAgentGateway.existsById(agentId)) {
            objErrorFormatter.errorEntityNotExists("El agente solicitado no existe.");
        }

        objVoiceAgentGateway.deleteById(agentId);
    }

    @Override
    public VoiceAgent createVoiceAgent(VoiceAgent voiceAgent) {
        return objVoiceAgentGateway.save(voiceAgent);
    }
}
