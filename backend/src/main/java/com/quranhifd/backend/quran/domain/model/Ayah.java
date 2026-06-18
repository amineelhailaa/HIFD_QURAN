package com.quranhifd.backend.quran.domain.model;

import com.quranhifd.backend.quran.domain.values.*;

public class Ayah {
        private final AyahId ayahId;
        private final SurahId surahId;
        private final AyahContent ayahContent;
        private final AyahRankInSurah ayahRankInSurah;
        private final PageNumber pageNumber;



    public Ayah(AyahId ayahId, AyahContent ayahContent, SurahId surahId, AyahRankInSurah ayahRankInSurah, PageNumber pageNumber ) {
        this.ayahId = ayahId;
        this.surahId = surahId;
        this.ayahRankInSurah = ayahRankInSurah;
        this.pageNumber = pageNumber;
        this.ayahContent = ayahContent;
    }

    public AyahId getAyahId() {
        return ayahId;
    }

    public SurahId getSurahId() {
        return surahId;
    }

    public AyahContent getAyahContent() {
        return ayahContent;
    }

    public AyahRankInSurah getAyahRankInSurah() {
        return ayahRankInSurah;
    }

    public PageNumber getPageNumber() {
        return pageNumber;
    }
}
