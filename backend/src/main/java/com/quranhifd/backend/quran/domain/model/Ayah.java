package com.quranhifd.backend.quran.domain.model;

import com.quranhifd.backend.quran.domain.values.*;

public class Ayah {
    private AyahId ayahId;
    private SurahId surahId;
    private AyahContent ayahContent;
    private NumberInSurah numberInSurah;
    private PageNumber pageNumber;


    public Ayah(AyahId ayahId,AyahContent ayahContent, SurahId surahId, NumberInSurah numberInSurah, PageNumber pageNumber ) {

        this.ayahId = ayahId;
        this.surahId = surahId;
        this.numberInSurah = numberInSurah;
        this.pageNumber = pageNumber;
        this.ayahContent = ayahContent;

    }
}
