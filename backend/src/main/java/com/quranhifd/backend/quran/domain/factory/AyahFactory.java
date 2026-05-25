package com.quranhifd.backend.quran.domain.factory;

import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import com.quranhifd.backend.quran.domain.service.QuranRules;
import com.quranhifd.backend.quran.domain.values.AyahContent;
import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.PageNumber;
import com.quranhifd.backend.quran.domain.values.SurahId;

import com.quranhifd.backend.quran.domain.values.SurahRank;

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
