package com.quranhifd.backend.quran.domain.provider;

import com.quranhifd.backend.quran.domain.values.SurahRank;

public interface QuranMetadataProvider {
    int getMaxAyahForSurah(SurahRank surahRank);
}
