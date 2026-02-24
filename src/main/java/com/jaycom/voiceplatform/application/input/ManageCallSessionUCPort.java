package com.jaycom.voiceplatform.application.input;

import com.jaycom.voiceplatform.domain.models.CallSession;

public interface ManageCallSessionUCPort {
    CallSession createCallSession(CallSession callSession);
}
