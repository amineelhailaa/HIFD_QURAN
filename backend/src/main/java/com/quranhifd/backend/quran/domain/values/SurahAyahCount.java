package com.quranhifd.backend.quran.domain.values;

public record SurahAyahCount(int value) {
    public SurahAyahCount{
        if (value < 1)
            throw new IllegalArgumentException("surah ayah count must be positive");
    }
}
