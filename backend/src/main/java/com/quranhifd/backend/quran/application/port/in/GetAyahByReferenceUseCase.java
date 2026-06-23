package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.AyahDetailsResult;

public interface GetAyahByReferenceUseCase {
    AyahDetailsResult execute(int surahRank, int ayahRankInSurah);
}