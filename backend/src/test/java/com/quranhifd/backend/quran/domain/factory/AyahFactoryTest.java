package com.quranhifd.backend.quran.domain.factory;

import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import com.quranhifd.backend.quran.domain.service.QuranRules;
import com.quranhifd.backend.quran.domain.values.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class AyahFactoryTest {

    private AyahFactory ayahFactory;
    private QuranMetadataProvider quranMetadataProvider;

    @BeforeEach
    void setUp() {
        quranMetadataProvider = Mockito.mock(QuranMetadataProvider.class);
        QuranRules quranRules = new QuranRules(quranMetadataProvider);
        ayahFactory = new AyahFactory(quranRules);
    }

    @Test
    void shouldCreateAyahWhenRulePasses() {
        when(quranMetadataProvider.getMaxAyahForSurah(any())).thenReturn(7);

        Ayah ayah = ayahFactory.create(
            new SurahId(UUID.randomUUID()),
            new SurahRank(1),
            new AyahContent("Bismillah"),
            new AyahRankInSurah(7),
            new PageNumber(1)
        );

        assertNotNull(ayah);
    }

    @Test
    void shouldThrowExceptionWhenRuleFails() {
        when(quranMetadataProvider.getMaxAyahForSurah(any())).thenReturn(7);

        assertThrows(IllegalArgumentException.class, () -> {
            ayahFactory.create(
                new SurahId(UUID.randomUUID()),
                new SurahRank(1),
                new AyahContent("Too far"),
                new AyahRankInSurah(8),
                new PageNumber(1)
            );
        });
    }
}
