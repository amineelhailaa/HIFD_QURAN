package com.quranhifd.backend.quran.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import com.quranhifd.backend.quran.domain.values.SurahId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import com.quranhifd.backend.quran.infrastructure.out.persistence.jpa.SurahJpaRepository;
import com.quranhifd.backend.quran.infrastructure.out.persistence.mapper.SurahMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SurahJpaRepositoryAdapter implements SurahRepository {

    private final SurahJpaRepository jpaRepository;
    private final SurahMapper mapper;

    public SurahJpaRepositoryAdapter(SurahJpaRepository jpaRepository, SurahMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Surah save(Surah surah) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(surah)));
    }

    @Override
    public Optional<Surah> findById(SurahId surahId) {
        return jpaRepository.findById(surahId.surahId())
            .map(entity -> mapper.toDomain(entity));
    }

    @Override
    public Optional<Surah> findByRank(SurahRank surahRank) {
        return jpaRepository.findByRank(surahRank.value())
            .map(entity -> mapper.toDomain(entity));
    }

    @Override
    public List<Surah> findAll() {
        return jpaRepository.findAllByOrderByRankAsc()
            .stream()
            .map(entity -> mapper.toDomain(entity))
            .toList();
    }
}
