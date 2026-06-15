package com.quranhifd.backend.quran.infrastructure.out.persistence.jpa;

import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.AyahEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AyahJpaRepository extends JpaRepository<AyahEntity, UUID> {
    List<AyahEntity> findBySurahIdOrderByRankInSurahAsc(UUID surahId);
}
