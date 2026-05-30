package com.quranhifd.backend.quran.infrastructure.Adapter;

import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.repository.AyahRepository;
import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.SurahId;
import com.quranhifd.backend.quran.infrastructure.persistence.mapper.AyahMapper;
import com.quranhifd.backend.quran.infrastructure.persistence.repository.AyahJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AyahJpaRepositoryAdapter implements AyahRepository {

    private final AyahJpaRepository jpaRepository;
    private final AyahMapper mapper;

    public AyahJpaRepositoryAdapter(AyahJpaRepository jpaRepository, AyahMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Ayah> findById(AyahId ayahId) {
        return jpaRepository.findById(ayahId.ayahId())
            .map(entity -> mapper.toDomain(entity));
    }

    @Override
    public List<Ayah> findBySurahId(SurahId surahId) {
        return jpaRepository.findBySurahId(surahId.surahId())
            .stream()
            .map(entity -> mapper.toDomain(entity))
            .toList();
    }
}
