package com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa;

import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.SessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionJpaRepository extends JpaRepository<SessionEntity, UUID> {
    Optional<SessionEntity> findTopByPlanIdAndStatusOrderByCreatedAtDesc(UUID planId, String status);
    Optional<SessionEntity> findTopByPlanIdAndStatusAndCompletedAtIsNotNullOrderByCompletedAtDescCreatedAtDesc(UUID planId, String status);
    List<SessionEntity> findAllByPlanId(UUID planId);
}
