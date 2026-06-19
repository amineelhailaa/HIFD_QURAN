package com.quranhifd.backend.quran.domain.model;

import com.quranhifd.backend.quran.domain.values.*;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SurahTest {

    @Test
    void shouldCreateAyahWhenRankIsValid() {
        Surah surah = new Surah(
            new SurahId(UUID.randomUUID()),
            new SurahRank(1),
            "Al-Fatiha",
            new SurahAyahCount(7)
        );

        Ayah ayah = surah.createAyah(
            new AyahId(UUID.randomUUID()),
            new AyahContent("Bismillah"),
            new AyahRankInSurah(7),
            new PageNumber(1)
        );

        assertNotNull(ayah);
    }

    @Test
    void shouldThrowExceptionWhenAyahRankExceedsCount() {
        Surah surah = new Surah(
            new SurahId(UUID.randomUUID()),
            new SurahRank(1),
            "Al-Fatiha",
            new SurahAyahCount(7)
        );

        assertThrows(IllegalArgumentException.class, () -> {
            surah.createAyah(
                new AyahId(UUID.randomUUID()),
                new AyahContent("Too far"),
                new AyahRankInSurah(8),
                new PageNumber(1)
            );
        });
    }
}
