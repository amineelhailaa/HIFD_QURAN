package com.quranhifd.backend.memorization.domain.values;

public record SurahBoundary(int surahRank, int ayahCount) {
    public SurahBoundary {
        if (surahRank < 1 || surahRank > 114) {
            throw new IllegalArgumentException("surahRank must be between 1 and 114");
        }
        if (ayahCount < 1) {
            throw new IllegalArgumentException("ayahCount must be >= 1");
        }
    }
}
