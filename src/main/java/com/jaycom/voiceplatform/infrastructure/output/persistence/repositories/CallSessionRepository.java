package com.jaycom.voiceplatform.infrastructure.output.persistence.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jaycom.voiceplatform.infrastructure.output.persistence.entities.CallSessionEntity;

@Repository
public interface CallSessionRepository extends JpaRepository<CallSessionEntity, String> {
    
}
