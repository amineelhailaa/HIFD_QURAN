package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.SurahId;

public interface GetAyahAudioUrlUserCase {
    String execute(SurahId surahId, AyahRankInSurah ayahRankInSurah);
}
