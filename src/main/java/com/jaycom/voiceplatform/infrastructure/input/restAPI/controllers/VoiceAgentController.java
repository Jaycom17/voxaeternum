package com.jaycom.voiceplatform.infrastructure.input.restAPI.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jaycom.voiceplatform.application.input.ManageVoiceAgentUCPort;
import com.jaycom.voiceplatform.domain.models.VoiceAgent;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.mappers.VoiceAgentMapperDomRest;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.requestDTO.VoiceAgentReqDTO;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.responseDTO.VoiceAgentDetailResDTO;
import com.jaycom.voiceplatform.infrastructure.input.restAPI.responseDTO.VoiceAgentResDTO;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/agents")
public class VoiceAgentController {
    private final ManageVoiceAgentUCPort manageVoiceAgentUCPort;
    private final VoiceAgentMapperDomRest voiceAgentMapperDomRest;

    public VoiceAgentController(ManageVoiceAgentUCPort manageVoiceAgentUCPort,
            VoiceAgentMapperDomRest voiceAgentMapperDomRest) {
        this.manageVoiceAgentUCPort = manageVoiceAgentUCPort;
        this.voiceAgentMapperDomRest = voiceAgentMapperDomRest;
        ;
    }

    @PostMapping("")
    public VoiceAgentDetailResDTO createVoiceAgent(@Valid @RequestBody VoiceAgentReqDTO request) {

        VoiceAgent voiceAgent = voiceAgentMapperDomRest.toDomain(request);

        VoiceAgent createdAgent = manageVoiceAgentUCPort.createVoiceAgent(voiceAgent);

        return voiceAgentMapperDomRest.toDetailResDTO(createdAgent);
    }

    @GetMapping("")
    public List<VoiceAgentResDTO> listVoiceAgents() {

        return manageVoiceAgentUCPort.getAllVoiceAgents().stream()
                .map(voiceAgentMapperDomRest::toResDTO)
                .toList();
    }

    @GetMapping("/{agentId}")
    public VoiceAgentDetailResDTO getVoiceAgent(@PathVariable String agentId) {

        VoiceAgent voiceAgent = manageVoiceAgentUCPort.getVoiceAgentById(agentId);

        return voiceAgentMapperDomRest.toDetailResDTO(voiceAgent);
    }

    @PutMapping("/{agentId}")
    public VoiceAgentDetailResDTO updateVoiceAgent(@PathVariable String agentId,
            @Valid @RequestBody VoiceAgentReqDTO request) {

        VoiceAgent voiceAgent = voiceAgentMapperDomRest.toDomain(request);

        VoiceAgent updatedAgent = manageVoiceAgentUCPort.updateVoiceAgent(agentId, voiceAgent);

        return voiceAgentMapperDomRest.toDetailResDTO(updatedAgent);
    }

    @DeleteMapping("/{agentId}")
    public void deleteVoiceAgent(@PathVariable String agentId) {

        manageVoiceAgentUCPort.deleteVoiceAgent(agentId);
    }
}
