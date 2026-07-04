package com.quranhifd.backend.quran.infrastructure.out.persistence.jpa;

import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.SurahEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SurahJpaRepository extends JpaRepository<SurahEntity, UUID> {
    Optional<SurahEntity> findByRank(int rank);
    List<SurahEntity> findAllByOrderByRankAsc();
}
