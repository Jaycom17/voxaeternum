package com.jaycom.voiceplatform.infrastructure.input.restAPI.controllers;

import java.time.Instant;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jaycom.voiceplatform.application.input.ManageCallSessionUCPort;
import com.jaycom.voiceplatform.domain.models.CallSession;
import com.jaycom.voiceplatform.domain.models.ChannelType;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.mappers.CallSessionMapperDomRest;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.requestDTO.CallSessionReqDTO;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.responseDTO.CallSessionResDTO;
import com.jaycom.voiceplatform.infrastructure.input.websocket.dto.ChatMessageRes;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/call")
public class CallController {
    private final ManageCallSessionUCPort manageCallSessionUCPort;
    private final CallSessionMapperDomRest callSessionMapperDomRest;
    private final SimpMessagingTemplate messagingTemplate;

    public CallController(ManageCallSessionUCPort manageCallSessionUCPort,
            CallSessionMapperDomRest callSessionMapperDomRest,
            SimpMessagingTemplate messagingTemplate) {
        this.manageCallSessionUCPort = manageCallSessionUCPort;
        this.callSessionMapperDomRest = callSessionMapperDomRest;
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping("")
    public CallSessionResDTO makeCall(@Valid @RequestBody CallSessionReqDTO request) {
        CallSession callSession = this.callSessionMapperDomRest.toDomain(request);
        
        CallSession objCallSession = manageCallSessionUCPort.createCallSession(callSession);

        if (ChannelType.WEB.equals(objCallSession.getChannelType())
                && (objCallSession.getPhoneNumber() == null || objCallSession.getPhoneNumber().trim().isEmpty())) {
            ChatMessageRes startedEvent = new ChatMessageRes(
                    objCallSession.getId(),
                    "system",
                    "CALL_STARTED",
                    "Call started. You can speak now.",
                    Instant.now());
            messagingTemplate.convertAndSend("/topic/calls/" + objCallSession.getId(), startedEvent);
        }

        return callSessionMapperDomRest.toResDTO(objCallSession);
    }
}
