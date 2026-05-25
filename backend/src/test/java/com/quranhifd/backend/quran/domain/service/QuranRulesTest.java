package com.quranhifd.backend.quran.domain.service;

import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuranRulesTest {

    @Mock
    private QuranMetadataProvider quranMetadataProvider;

    @InjectMocks
    private QuranRules quranRules;

    @Test
    void acceptsAnAyahWithinTheSurahRange() {
        when(quranMetadataProvider.getMaxAyahForSurah(new SurahRank(1))).thenReturn(7);

        assertTrue(quranRules.isAyahBelongsToSurah(new SurahRank(1), new AyahRankInSurah(7)));
        assertDoesNotThrow(() -> quranRules.validateAyahBelongsToSurah(new SurahRank(1), new AyahRankInSurah(7)));
    }

    @Test
    void rejectsAnAyahOutsideTheSurahRange() {
        when(quranMetadataProvider.getMaxAyahForSurah(new SurahRank(1))).thenReturn(7);

        assertFalse(quranRules.isAyahBelongsToSurah(new SurahRank(1), new AyahRankInSurah(8)));
        assertThrows(IllegalArgumentException.class,
                () -> quranRules.validateAyahBelongsToSurah(new SurahRank(1), new AyahRankInSurah(8)));
    }
}
