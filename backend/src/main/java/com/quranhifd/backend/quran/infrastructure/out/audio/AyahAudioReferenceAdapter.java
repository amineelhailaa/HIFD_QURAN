package com.quranhifd.backend.quran.infrastructure.out.audio;

import com.quranhifd.backend.quran.application.port.out.AyahAudioReferencePort;
import com.quranhifd.backend.quran.application.port.out.AyahAudioUrlResolver;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.domain.values.SurahRank;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

public class AyahAudioReferenceAdapter implements AyahAudioReferencePort {

    private final AyahAudioUrlResolver audioUrlResolver;

    public AyahAudioReferenceAdapter(AyahAudioUrlResolver audioUrlResolver) {
        this.audioUrlResolver = audioUrlResolver;
    }

    @Override
    public Optional<URI> resolve(UUID reciterId, int surahRank, int ayahRankInSurah) {
        return audioUrlResolver.resolve(
                new ReciterId(reciterId),
                new SurahRank(surahRank),
                new AyahRankInSurah(ayahRankInSurah)
        );
    }
}
