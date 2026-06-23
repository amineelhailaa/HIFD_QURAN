package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.port.in.FetchAyahAudioUrlUseCase;
import com.quranhifd.backend.quran.application.port.out.AyahAudioUrlResolver;
import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.repository.AyahRepository;
import com.quranhifd.backend.quran.domain.repository.ReciterRepository;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.ReciterId;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

public class FetchAyahAudioUrlUseCaseImpl implements FetchAyahAudioUrlUseCase {

    private final AyahRepository ayahRepository;
    private final SurahRepository surahRepository;
    private final ReciterRepository reciterRepository;
    private final AyahAudioUrlResolver audioUrlResolver;

    public FetchAyahAudioUrlUseCaseImpl(
            AyahRepository ayahRepository,
            SurahRepository surahRepository,
            ReciterRepository reciterRepository,
            AyahAudioUrlResolver audioUrlResolver
    ) {
        this.ayahRepository = ayahRepository;
        this.surahRepository = surahRepository;
        this.reciterRepository = reciterRepository;
        this.audioUrlResolver = audioUrlResolver;
    }

    @Override
    public Optional<URI> execute(UUID reciterId, UUID ayahId) {
        ReciterId rId = new ReciterId(reciterId);
        AyahId aId = new AyahId(ayahId);

        if (reciterRepository.findById(rId).isEmpty()) {
            return Optional.empty();
        }

        Optional<Ayah> ayah = ayahRepository.findById(aId);
        if (ayah.isEmpty()) {
            return Optional.empty();
        }

        Optional<Surah> surah = surahRepository.findById(ayah.get().getSurahId());
        if (surah.isEmpty()) {
            return Optional.empty();
        }

        return audioUrlResolver.resolve(
                rId,
                surah.get().getSurahRank(),
                ayah.get().getAyahRankInSurah()
        );
    }
}