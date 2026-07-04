package com.quranhifd.backend.quran.domain.repository;

import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.values.SurahId;
import com.quranhifd.backend.quran.domain.values.SurahRank;

import java.util.List;
import java.util.Optional;

public interface SurahRepository {
    Surah save(Surah surah);
    Optional<Surah> findById(SurahId surahId);
    Optional<Surah> findByRank(SurahRank surahRank);
    List<Surah> findAll();
}
