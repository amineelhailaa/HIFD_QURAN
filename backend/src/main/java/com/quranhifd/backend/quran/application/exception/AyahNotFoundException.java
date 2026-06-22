package com.quranhifd.backend.quran.application.exception;

import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.SurahRank;

public class AyahNotFoundException extends RuntimeException {

    public AyahNotFoundException(AyahId ayahId) {
        super("Ayah not found: " + ayahId.ayahId());
    }

    public AyahNotFoundException(SurahRank surahRank, AyahRankInSurah ayahRankInSurah) {
        super("Ayah not found: surah " + surahRank.value() + ", ayah " + ayahRankInSurah.value());
    }
}
