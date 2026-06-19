package com.quranhifd.backend.quran.domain.factory;

import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.service.QuranRules;
import com.quranhifd.backend.quran.domain.values.*;

import java.util.UUID;

public class AyahFactory {
    private final QuranRules quranRules;
    public AyahFactory ( QuranRules quranRules) {
        this.quranRules = quranRules;
    }


    public Ayah create(SurahId surahId,
                       SurahRank surahRank,
                       AyahContent content,
                       AyahRankInSurah ayahRankInSurah,
                       PageNumber pageNumber) {
        this.quranRules.validateAyahBelongsToSurah(surahRank, ayahRankInSurah);
        return new Ayah(new AyahId(UUID.randomUUID()), content, surahId, ayahRankInSurah, pageNumber);
    }
}
