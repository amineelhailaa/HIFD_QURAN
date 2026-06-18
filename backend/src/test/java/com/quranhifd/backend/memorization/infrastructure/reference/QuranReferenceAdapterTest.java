package com.quranhifd.backend.memorization.infrastructure.reference;

import com.quranhifd.backend.memorization.application.exception.QuranReferenceNotFoundException;
import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.quran.application.port.out.SurahQueryPort;
import com.quranhifd.backend.quran.application.port.out.model.AyahProjection;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class QuranReferenceAdapterTest {

    private final SurahQueryPort surahQueryPort = mock(SurahQueryPort.class);
    private final QuranReferenceAdapter adapter = new QuranReferenceAdapter(surahQueryPort);

    @Test
    void shouldReturnOneAyahViewPerRequestedRef() {
        AyahRef ref = new AyahRef(1, 1);
        when(surahQueryPort.getAyahsBySurahRankAndRanks(1, List.of(1)))
                .thenReturn(List.of(new AyahProjection("Al-Fatiha", "Bismillah")));

        List<AyahView> result = adapter.getAyahsByRefs(List.of(ref));

        assertEquals(1, result.size());
        assertEquals("Al-Fatiha", result.get(0).surahName());
        assertEquals("Bismillah", result.get(0).ayahContent());
    }

    @Test
    void shouldThrowWhenRequestedRefIsMissing() {
        AyahRef ref = new AyahRef(1, 1);
        when(surahQueryPort.getAyahsBySurahRankAndRanks(1, List.of(1)))
                .thenReturn(List.of());

        QuranReferenceNotFoundException ex = assertThrows(
                QuranReferenceNotFoundException.class,
                () -> adapter.getAyahsByRefs(List.of(ref))
        );
        assertEquals(ref, ex.getAyahRef());
    }
}
