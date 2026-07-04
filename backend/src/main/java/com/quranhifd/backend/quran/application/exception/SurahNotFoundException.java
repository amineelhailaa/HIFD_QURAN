package com.quranhifd.backend.quran.application.exception;

import com.quranhifd.backend.quran.domain.values.SurahId;
import com.quranhifd.backend.quran.domain.values.SurahRank;

public class SurahNotFoundException extends RuntimeException {

    public SurahNotFoundException(SurahRank surahRank) {
        super("Surah not found for rank: " + surahRank.value());
    }

    public SurahNotFoundException(SurahId surahId) {
        super("Surah not found: " + surahId.surahId());
    }
}
