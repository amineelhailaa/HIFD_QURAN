package com.quranhifd.backend.quran.domain.values;

public record AyahRankInSurah(int value) {
    public AyahRankInSurah {
        if (value < 1)
            throw new IllegalArgumentException(" rank aya number in surah should be 1 or bigger");
    }
}
