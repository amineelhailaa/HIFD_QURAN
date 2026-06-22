package com.quranhifd.backend.quran.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.repository.AyahRepository;
import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.PageNumber;
import com.quranhifd.backend.quran.domain.values.SurahId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import com.quranhifd.backend.quran.infrastructure.out.persistence.jpa.AyahJpaRepository;
import com.quranhifd.backend.quran.infrastructure.out.persistence.mapper.AyahMapper;
import org.springframework.data.domain.PageRequest;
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
    public List<Ayah> saveAll(List<Ayah> ayahs) {
        return jpaRepository.saveAll(
                        ayahs.stream()
                                .map(mapper::toEntity)
                                .toList()
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Ayah> findById(AyahId ayahId) {
        return jpaRepository.findById(ayahId.ayahId())
            .map(entity -> mapper.toDomain(entity));
    }

    @Override
    public List<Ayah> findBySurahId(SurahId surahId) {
        return jpaRepository.findBySurahIdOrderByRankInSurahAsc(surahId.surahId())
            .stream()
            .map(entity -> mapper.toDomain(entity))
            .toList();
    }

    @Override
    public Optional<Ayah> findBySurahRankAndRankInSurah(SurahRank surahRank, AyahRankInSurah ayahRankInSurah) {
        return jpaRepository.findBySurahRankAndRankInSurah(surahRank.value(), ayahRankInSurah.value())
            .map(entity -> mapper.toDomain(entity));
    }

    @Override
    public List<Ayah> findByPageNumber(PageNumber pageNumber) {
        return jpaRepository.findByPageNumberOrderBySurahIdAscRankInSurahAsc(pageNumber.value())
            .stream()
            .map(entity -> mapper.toDomain(entity))
            .toList();
    }

    @Override
    public List<Ayah> searchByContent(String query, int page, int size) {
        return jpaRepository.searchByContent(query, PageRequest.of(page, size))
            .stream()
            .map(entity -> mapper.toDomain(entity))
            .toList();
    }

    @Override
    public List<Ayah> searchByContentAndSurahRank(String query, SurahRank surahRank, int page, int size) {
        return jpaRepository.searchByContentAndSurahRank(query, surahRank.value(), PageRequest.of(page, size))
            .stream()
            .map(entity -> mapper.toDomain(entity))
            .toList();
    }

    @Override
    public long countByContent(String query) {
        return jpaRepository.countByContent(query);
    }

    @Override
    public long countByContentAndSurahRank(String query, SurahRank surahRank) {
        return jpaRepository.countByContentAndSurahRank(query, surahRank.value());
    }
}
