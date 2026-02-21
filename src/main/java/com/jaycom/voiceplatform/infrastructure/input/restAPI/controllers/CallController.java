package com.jaycom.voiceplatform.infrastructure.input.restAPI.controllers;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jaycom.voiceplatform.application.input.ManageCallSessionUCPort;
import com.jaycom.voiceplatform.domain.models.CallSession;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.mappers.CallSessionMapperDomRest;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.requestDTO.CallSessionReqDTO;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.responseDTO.CallSessionResDTO;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/call")
public class CallController {
    private final ManageCallSessionUCPort manageCallSessionUCPort;
    private final CallSessionMapperDomRest callSessionMapperDomRest;

    public CallController(ManageCallSessionUCPort manageCallSessionUCPort,
            CallSessionMapperDomRest callSessionMapperDomRest) {
        this.manageCallSessionUCPort = manageCallSessionUCPort;
        this.callSessionMapperDomRest = callSessionMapperDomRest;
    }

    @PostMapping("")
    public CallSessionResDTO makeCall(@Valid @RequestBody CallSessionReqDTO request) {
        CallSession callSession = this.callSessionMapperDomRest.toDomain(request);
        
        CallSession objCallSession = manageCallSessionUCPort.createCallSession(callSession);

        return callSessionMapperDomRest.toResDTO(objCallSession);
    }
}
