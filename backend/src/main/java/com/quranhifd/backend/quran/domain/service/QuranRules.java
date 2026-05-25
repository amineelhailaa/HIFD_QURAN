package com.quranhifd.backend.quran.domain.service;

import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import org.springframework.stereotype.Service;

@Service
public class QuranRules {
    private final QuranMetadataProvider quranMetadataProvider;

    public QuranRules(QuranMetadataProvider quranMetadataProvider) {
        this.quranMetadataProvider = quranMetadataProvider;
    }

    public boolean isAyahBelongsToSurah(SurahRank surahRank, AyahRankInSurah ayahRankInSurah) {
        return ayahRankInSurah.value() <= quranMetadataProvider.getMaxAyahForSurah(surahRank);
    }

    public void validateAyahBelongsToSurah(SurahRank surahRank, AyahRankInSurah ayahRankInSurah) {
        if (!isAyahBelongsToSurah(surahRank, ayahRankInSurah)) {
            throw new IllegalArgumentException(
                    "Ayah " + ayahRankInSurah.value() + " does not exist in surah " + surahRank.value()
            );
        }
    }
}
