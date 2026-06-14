package com.quranhifd.backend.quran.domain.repository;

import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.SurahId;

import java.util.List;
import java.util.Optional;

public interface AyahRepository {
    List<Ayah> saveAll(List<Ayah> ayahs);
    Optional<Ayah> findById(AyahId ayahId);
    List<Ayah> findBySurahId(SurahId surahId);
}
