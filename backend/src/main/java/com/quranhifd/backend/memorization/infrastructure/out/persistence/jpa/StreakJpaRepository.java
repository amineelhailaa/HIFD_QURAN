package com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa;

import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.StreakEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StreakJpaRepository extends JpaRepository<StreakEntity, UUID> {
}
