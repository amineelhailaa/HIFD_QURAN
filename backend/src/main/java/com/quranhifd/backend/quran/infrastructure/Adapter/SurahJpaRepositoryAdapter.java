package com.quranhifd.backend.quran.infrastructure.Adapter;

import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import com.quranhifd.backend.quran.domain.values.SurahId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import com.quranhifd.backend.quran.infrastructure.persistence.mapper.SurahMapper;
import com.quranhifd.backend.quran.infrastructure.persistence.repository.SurahJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class SurahJpaRepositoryAdapter implements SurahRepository {

    private final SurahJpaRepository jpaRepository;
    private final SurahMapper mapper;

    public SurahJpaRepositoryAdapter(SurahJpaRepository jpaRepository, SurahMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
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
        return jpaRepository.findAll()
            .stream()
            .map(entity -> mapper.toDomain(entity))
            .collect(Collectors.toList());
    }
}
