package com.quranhifd.backend.memorization.application.exception;

import com.quranhifd.backend.memorization.domain.values.AyahRef;

public class QuranReferenceNotFoundException extends RuntimeException {
    private final AyahRef ayahRef;

    public QuranReferenceNotFoundException(AyahRef ayahRef) {
        super("Quran reference not found for ayah " + ayahRef.surahRank() + ":" + ayahRef.ayahRankInSurah());
        this.ayahRef = ayahRef;
    }

    public AyahRef getAyahRef() {
        return ayahRef;
    }
}
