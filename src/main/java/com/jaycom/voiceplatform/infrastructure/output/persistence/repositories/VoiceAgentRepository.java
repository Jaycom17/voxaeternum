package com.jaycom.voiceplatform.infrastructure.output.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jaycom.voiceplatform.infrastructure.output.persistence.entities.VoiceAgentEntity;

@Repository
public interface VoiceAgentRepository extends JpaRepository<VoiceAgentEntity, String> {
}
