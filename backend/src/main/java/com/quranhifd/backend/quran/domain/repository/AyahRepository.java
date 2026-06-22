package com.quranhifd.backend.quran.domain.repository;

import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.PageNumber;
import com.quranhifd.backend.quran.domain.values.SurahId;
import com.quranhifd.backend.quran.domain.values.SurahRank;

import java.util.List;
import java.util.Optional;

public interface AyahRepository {
    List<Ayah> saveAll(List<Ayah> ayahs);
    Optional<Ayah> findById(AyahId ayahId);
    List<Ayah> findBySurahId(SurahId surahId);
    Optional<Ayah> findBySurahRankAndRankInSurah(SurahRank surahRank, AyahRankInSurah ayahRankInSurah);
    List<Ayah> findByPageNumber(PageNumber pageNumber);
    List<Ayah> searchByContent(String query, int page, int size);
    List<Ayah> searchByContentAndSurahRank(String query, SurahRank surahRank, int page, int size);
    long countByContent(String query);
    long countByContentAndSurahRank(String query, SurahRank surahRank);
}
