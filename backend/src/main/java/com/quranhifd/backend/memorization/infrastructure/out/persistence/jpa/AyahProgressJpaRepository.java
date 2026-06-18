package com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa;

import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.AyahProgressEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AyahProgressJpaRepository extends JpaRepository<AyahProgressEntity, AyahProgressEntity.AyahProgressId> {
    List<AyahProgressEntity> findByPlanId(UUID planId);
    void deleteByPlanIdAndSurahRank(UUID planId, int surahRank);
}
