package com.quranhifd.backend.memorization.domain.values;

public record AyahRef(int surahRank, int ayahRankInSurah) {
    public AyahRef {
        if (surahRank < 1 || surahRank > 114) {
            throw new IllegalArgumentException("surahRank must be between 1 and 114");
        }
        if (ayahRankInSurah < 1) {
            throw new IllegalArgumentException("ayahRankInSurah must be >= 1");
        }
    }
}
