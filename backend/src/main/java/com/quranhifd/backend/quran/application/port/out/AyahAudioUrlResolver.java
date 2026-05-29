package com.quranhifd.backend.quran.application.port.out;

import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.SurahRank;

public interface AyahAudioUrlResolver {
    String resolve(SurahRank surahRank, AyahRankInSurah ayahRankInSurah);
}
