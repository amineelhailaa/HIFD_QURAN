package com.quranhifd.backend.quran.domain.model;

import com.quranhifd.backend.quran.domain.values.*;

public class Surah {
    private final SurahId surahId;
    private final SurahRank surahRank;
    private final SurahAyahCount surahAyahCount;
    private final String SurahName;

    public Surah ( SurahId surahId, SurahRank surahRank, String SurahName,  SurahAyahCount surahAyahCount ) {
        this.surahId = surahId;
        this.surahRank = surahRank;
        this.SurahName = SurahName;
        this.surahAyahCount = surahAyahCount;
    }

    public Ayah createAyah(AyahId ayahId, AyahContent content, AyahRankInSurah rank, PageNumber pageNumber) {
        if (rank.value() > surahAyahCount.value()) {
            throw new IllegalArgumentException(
                String.format("Ayah rank %d exceeds surah %d max ayah count of %d",
                    rank.value(), surahRank.value(), surahAyahCount.value())
            );
        }
        return new Ayah(ayahId, content, this.surahId, rank, pageNumber);
    }

    public SurahId getSurahId() {
        return surahId;
    }

    public SurahRank getSurahRank() {
        return surahRank;
    }

    public SurahAyahCount getSurahAyahCount() {
        return surahAyahCount;
    }

    public String getSurahName() {
        return SurahName;
    }
}
