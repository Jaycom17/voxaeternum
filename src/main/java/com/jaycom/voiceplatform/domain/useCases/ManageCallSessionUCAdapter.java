package com.jaycom.voiceplatform.domain.useCases;

import java.time.Instant;

import com.jaycom.voiceplatform.application.input.ManageCallSessionUCPort;
import com.jaycom.voiceplatform.application.output.ErrorFormatter;
import com.jaycom.voiceplatform.application.output.ManageCallSessionGatewayPort;
import com.jaycom.voiceplatform.application.output.ManageVoiceAgentGatewayPort;
import com.jaycom.voiceplatform.domain.models.CallSession;
import com.jaycom.voiceplatform.domain.models.ChannelType;
import com.jaycom.voiceplatform.domain.models.SessionStatus;

public class ManageCallSessionUCAdapter implements ManageCallSessionUCPort {

    private final ManageCallSessionGatewayPort objCallSessionGateway;
    private final ManageVoiceAgentGatewayPort objVoiceAgentGateway;
    private final ErrorFormatter objErrorFormatter;

    public ManageCallSessionUCAdapter(ManageCallSessionGatewayPort objCallSessionGateway,
            ManageVoiceAgentGatewayPort objVoiceAgentGateway,
            ErrorFormatter objErrorFormatter) {
        this.objCallSessionGateway = objCallSessionGateway;
        this.objVoiceAgentGateway = objVoiceAgentGateway;
        this.objErrorFormatter = objErrorFormatter;
    }

    @Override
    public CallSession createCallSession(CallSession callSession) {
        String phoneNumber = callSession.getPhoneNumber();
        ChannelType channelType = callSession.getChannelType();

        if (ChannelType.PHONE.equals(channelType) && (phoneNumber == null || phoneNumber.trim().isEmpty())) {
            this.objErrorFormatter.internalError("Se debe proporcionar un número de teléfono para realizar la llamada.");
        }

        if (callSession.getId() != null) {
            boolean voiceAgentExists = this.objVoiceAgentGateway.existsById(callSession.getId());
            if (!voiceAgentExists) {
                this.objErrorFormatter.internalError("El agente de voz especificado no existe.");
            }
        }

        if (ChannelType.WEB.equals(channelType) && (phoneNumber == null || phoneNumber.trim().isEmpty())) {
            callSession.setStatus(SessionStatus.ACTIVE);
        } else {
            callSession.setStatus(SessionStatus.CREATED);
        }
        callSession.setCreatedAt(Instant.now());

        CallSession objCreatedCallSession = this.objCallSessionGateway.createCallSession(callSession);

        return objCreatedCallSession;
    }
    
}
