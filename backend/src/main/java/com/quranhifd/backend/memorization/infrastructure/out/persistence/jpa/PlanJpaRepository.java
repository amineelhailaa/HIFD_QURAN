package com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa;

import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.PlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PlanJpaRepository extends JpaRepository<PlanEntity, UUID> {
    Optional<PlanEntity> findByStudentId(UUID studentId);
}
