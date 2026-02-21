package com.jaycom.voiceplatform.application.output;

import com.jaycom.voiceplatform.domain.models.CallSession;

public interface ManageCallSessionGatewayPort {
    CallSession createCallSession(CallSession callSession);
}
