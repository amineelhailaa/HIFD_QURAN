package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.port.out.AyahAudioUrlResolver;
import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.model.Reciter;
import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.repository.AyahRepository;
import com.quranhifd.backend.quran.domain.repository.ReciterRepository;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import com.quranhifd.backend.quran.domain.values.AyahContent;
import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.PageNumber;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.domain.values.SurahAyahCount;
import com.quranhifd.backend.quran.domain.values.SurahId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class FetchAyahAudioUrlUseCaseImplTest {

    private final AyahRepository ayahRepository = mock(AyahRepository.class);
    private final SurahRepository surahRepository = mock(SurahRepository.class);
    private final ReciterRepository reciterRepository = mock(ReciterRepository.class);
    private final AyahAudioUrlResolver audioUrlResolver = mock(AyahAudioUrlResolver.class);

    private final FetchAyahAudioUrlUseCaseImpl useCase = new FetchAyahAudioUrlUseCaseImpl(
            ayahRepository,
            surahRepository,
            reciterRepository,
            audioUrlResolver
    );

    @Test
    void resolvesTheAudioUrlFromTheSelectedReciterAndAyah() {
        ReciterId reciterId = new ReciterId(UUID.randomUUID());
        AyahId ayahId = new AyahId(UUID.randomUUID());
        SurahId surahId = new SurahId(UUID.randomUUID());
        AyahRankInSurah ayahRank = new AyahRankInSurah(255);
        SurahRank surahRank = new SurahRank(2);
        URI expectedUri = URI.create("https://cdn.example/7/262.mp3");

        when(reciterRepository.findById(reciterId))
                .thenReturn(Optional.of(new Reciter(reciterId, "Reciter", "reciter")));
        when(ayahRepository.findById(ayahId))
                .thenReturn(Optional.of(new Ayah(ayahId, new AyahContent("content"), surahId, ayahRank, new PageNumber(42))));
        when(surahRepository.findById(surahId))
                .thenReturn(Optional.of(new Surah(surahId, surahRank, "Al-Baqarah", new SurahAyahCount(286))));
        when(audioUrlResolver.resolve(reciterId, surahRank, ayahRank))
                .thenReturn(Optional.of(expectedUri));

        assertEquals(Optional.of(expectedUri), useCase.execute(reciterId, ayahId));
        verify(audioUrlResolver).resolve(reciterId, surahRank, ayahRank);
    }

    @Test
    void returnsEmptyWhenTheReciterDoesNotExist() {
        ReciterId reciterId = new ReciterId(UUID.randomUUID());
        AyahId ayahId = new AyahId(UUID.randomUUID());

        when(reciterRepository.findById(reciterId)).thenReturn(Optional.empty());

        assertTrue(useCase.execute(reciterId, ayahId).isEmpty());
        verifyNoInteractions(ayahRepository, surahRepository, audioUrlResolver);
    }

    @Test
    void returnsEmptyWhenTheAyahDoesNotExist() {
        ReciterId reciterId = new ReciterId(UUID.randomUUID());
        AyahId ayahId = new AyahId(UUID.randomUUID());

        when(reciterRepository.findById(reciterId))
                .thenReturn(Optional.of(new Reciter(reciterId, "Reciter", "reciter")));
        when(ayahRepository.findById(ayahId)).thenReturn(Optional.empty());

        assertTrue(useCase.execute(reciterId, ayahId).isEmpty());
        verifyNoInteractions(surahRepository, audioUrlResolver);
    }

    @Test
    void returnsEmptyWhenTheAyahReferencesAnUnknownSurah() {
        ReciterId reciterId = new ReciterId(UUID.randomUUID());
        AyahId ayahId = new AyahId(UUID.randomUUID());
        SurahId surahId = new SurahId(UUID.randomUUID());

        when(reciterRepository.findById(reciterId))
                .thenReturn(Optional.of(new Reciter(reciterId, "Reciter", "reciter")));
        when(ayahRepository.findById(ayahId))
                .thenReturn(Optional.of(new Ayah(
                        ayahId,
                        new AyahContent("content"),
                        surahId,
                        new AyahRankInSurah(1),
                        new PageNumber(1)
                )));
        when(surahRepository.findById(surahId)).thenReturn(Optional.empty());

        assertTrue(useCase.execute(reciterId, ayahId).isEmpty());
        verifyNoInteractions(audioUrlResolver);
    }
}
