package com.jaycom.voiceplatform.infrastructure.input.websocket.controllers;

import java.time.Instant;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.jaycom.voiceplatform.infrastructure.input.websocket.dto.ChatMessageReq;
import com.jaycom.voiceplatform.infrastructure.input.websocket.dto.ChatMessageRes;
import com.jaycom.voiceplatform.infrastructure.input.websocket.service.OpenAiChatService;

@Controller
public class CallWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final OpenAiChatService openAiChatService;

    public CallWebSocketController(SimpMessagingTemplate messagingTemplate, OpenAiChatService openAiChatService) {
        this.messagingTemplate = messagingTemplate;
        this.openAiChatService = openAiChatService;
    }

    @MessageMapping("/calls/{callId}/chat")
    public void handleChat(@DestinationVariable String callId, ChatMessageReq request) {
        if (request == null || request.getMessage() == null || request.getMessage().isBlank()) {
            ChatMessageRes error = new ChatMessageRes(callId, "system", "ASSISTANT_ERROR",
                    "Message is required.", Instant.now());
            messagingTemplate.convertAndSend("/topic/calls/" + callId, error);
            return;
        }

        ChatMessageRes userEvent = new ChatMessageRes(callId, "user", "USER_MESSAGE",
                request.getMessage().trim(), Instant.now());
        messagingTemplate.convertAndSend("/topic/calls/" + callId, userEvent);

        String reply = openAiChatService.generateReply(request.getMessage());
        ChatMessageRes assistantEvent = new ChatMessageRes(callId, "assistant", "ASSISTANT_MESSAGE",
                reply, Instant.now());
        messagingTemplate.convertAndSend("/topic/calls/" + callId, assistantEvent);
    }
}
