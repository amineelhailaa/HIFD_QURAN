package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.AyahDetailsResult;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.SurahRank;

public interface GetAyahByReferenceUseCase {
    AyahDetailsResult execute(SurahRank surahRank, AyahRankInSurah ayahRankInSurah);
}
