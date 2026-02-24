package com.jaycom.voiceplatform.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jaycom.voiceplatform.application.output.ErrorFormatter;
import com.jaycom.voiceplatform.application.output.ManageCallSessionGatewayPort;
import com.jaycom.voiceplatform.application.output.ManageVoiceAgentGatewayPort;
import com.jaycom.voiceplatform.domain.useCases.ManageCallSessionUCAdapter;
import com.jaycom.voiceplatform.domain.useCases.ManageVoiceAgentUCAdapter;

@Configuration
public class BeanConfiguration {

    @Bean
    public ManageCallSessionUCAdapter createManageCallSessionUCPort (ManageCallSessionGatewayPort objCallSessionGateway,
            ErrorFormatter objErrorFormatter, ManageVoiceAgentGatewayPort objVoiceAgentGateway) {
        ManageCallSessionUCAdapter objManageCallSessionUC = new ManageCallSessionUCAdapter(objCallSessionGateway, objVoiceAgentGateway, objErrorFormatter);

        return objManageCallSessionUC;
    }

    @Bean
    public ManageVoiceAgentUCAdapter createManageVoiceAgentUCPort(ManageVoiceAgentGatewayPort objVoiceAgentGateway,
            ErrorFormatter objErrorFormatter) {
        ManageVoiceAgentUCAdapter objManageVoiceAgentUC = new ManageVoiceAgentUCAdapter(objVoiceAgentGateway, objErrorFormatter);

        return objManageVoiceAgentUC;
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
