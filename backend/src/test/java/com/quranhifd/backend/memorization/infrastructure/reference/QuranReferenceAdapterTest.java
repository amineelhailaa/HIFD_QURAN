package com.quranhifd.backend.memorization.infrastructure.reference;

import com.quranhifd.backend.memorization.application.exception.QuranReferenceNotFoundException;
import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.ReciterId;
import com.quranhifd.backend.quran.application.port.out.AyahAudioUrlResolver;
import com.quranhifd.backend.quran.application.port.out.SurahQueryPort;
import com.quranhifd.backend.quran.application.port.out.model.AyahProjection;
import com.quranhifd.backend.quran.domain.repository.ReciterRepository;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class QuranReferenceAdapterTest {

    private final SurahQueryPort surahQueryPort = mock(SurahQueryPort.class);
    private final ReciterRepository reciterRepository = mock(ReciterRepository.class);
    private final AyahAudioUrlResolver audioUrlResolver = mock(AyahAudioUrlResolver.class);
    private final QuranReferenceAdapter adapter =
            new QuranReferenceAdapter(surahQueryPort, reciterRepository, audioUrlResolver);

    private final ReciterId reciterId = new ReciterId(UUID.randomUUID());

    @Test
    void shouldReturnOneAyahViewPerRequestedRefWithResolvedAudio() {
        AyahRef ref = new AyahRef(1, 1);
        when(surahQueryPort.getAyahsBySurahRankAndRanks(1, List.of(1)))
                .thenReturn(List.of(new AyahProjection("Al-Fatiha", "Bismillah")));
        URI audio = URI.create("https://cdn.example/1/1.mp3");
        when(audioUrlResolver.resolve(any(), any(), any())).thenReturn(Optional.of(audio));

        List<AyahView> result = adapter.getAyahsByRefs(reciterId, List.of(ref));

        assertEquals(1, result.size());
        assertEquals("Al-Fatiha", result.get(0).surahName());
        assertEquals("Bismillah", result.get(0).ayahContent());
        assertEquals(Optional.of(audio), result.get(0).audioUrl());
    }

    @Test
    void shouldThrowWhenRequestedRefIsMissing() {
        AyahRef ref = new AyahRef(1, 1);
        when(surahQueryPort.getAyahsBySurahRankAndRanks(1, List.of(1)))
                .thenReturn(List.of());

        QuranReferenceNotFoundException ex = assertThrows(
                QuranReferenceNotFoundException.class,
                () -> adapter.getAyahsByRefs(reciterId, List.of(ref))
        );
        assertEquals(ref, ex.getAyahRef());
    }

    @Test
    void reciterExistsReflectsRepository() {
        UUID id = UUID.randomUUID();
        when(reciterRepository.findById(any())).thenReturn(Optional.empty());
        assertEquals(false, adapter.reciterExists(id));
    }
}
