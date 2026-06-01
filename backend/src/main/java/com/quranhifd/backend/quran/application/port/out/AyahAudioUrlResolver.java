package com.quranhifd.backend.quran.application.port.out;

import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.domain.values.SurahRank;

import java.net.URI;
import java.util.Optional;

public interface AyahAudioUrlResolver {
    Optional<URI> resolve(ReciterId reciterId, SurahRank surahRank, AyahRankInSurah ayahRankInSurah);
}
