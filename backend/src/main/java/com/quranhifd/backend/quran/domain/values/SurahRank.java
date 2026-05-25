package com.quranhifd.backend.quran.domain.values;

public record SurahRank(int value) {
    public SurahRank{
        if (value < 1 || value > 114 )
            throw new IllegalArgumentException("surah rank number must be between 1 and 114");
    }
}
