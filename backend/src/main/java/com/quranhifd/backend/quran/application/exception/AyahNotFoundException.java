package com.quranhifd.backend.quran.application.exception;

import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.SurahRank;

import java.util.UUID;

public class AyahNotFoundException extends RuntimeException {

    public AyahNotFoundException(AyahId ayahId) {
        super("Ayah not found: " + ayahId.ayahId());
    }

    public AyahNotFoundException(UUID ayahId) {
        super("Ayah not found: " + ayahId);
    }

    public AyahNotFoundException(SurahRank surahRank, AyahRankInSurah ayahRankInSurah) {
        super("Ayah not found: surah " + surahRank.value() + ", ayah " + ayahRankInSurah.value());
    }
}