package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.dto.SurahDetailsResult;
import com.quranhifd.backend.quran.application.exception.SurahNotFoundException;
import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.repository.AyahRepository;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import com.quranhifd.backend.quran.domain.values.AyahContent;
import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.PageNumber;
import com.quranhifd.backend.quran.domain.values.SurahAyahCount;
import com.quranhifd.backend.quran.domain.values.SurahId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetSurahDetailsUseCaseImplTest {

    private final SurahRepository surahRepository = mock(SurahRepository.class);
    private final AyahRepository ayahRepository = mock(AyahRepository.class);
    private final GetSurahDetailsUseCaseImpl useCase =
            new GetSurahDetailsUseCaseImpl(surahRepository, ayahRepository);

    @Test
    void pagesTheAyahsAndKeepsSurahSummaryOnEveryPage() {
        SurahId surahId = new SurahId(UUID.randomUUID());
        Surah surah = new Surah(surahId, new SurahRank(2), "Al-Baqarah", new SurahAyahCount(286));
        when(surahRepository.findByRank(new SurahRank(2))).thenReturn(Optional.of(surah));
        when(ayahRepository.findBySurahId(surahId)).thenReturn(ayahs(surahId, 25));

        SurahDetailsResult result = useCase.execute(new SurahRank(2), PageRequest.of(1, 10));

        assertEquals(2, result.surah().rank());
        assertEquals(10, result.ayahs().getContent().size());
        assertEquals(25, result.ayahs().getTotalElements());
        assertEquals(11, result.ayahs().getContent().get(0).rankInSurah());
    }

    @Test
    void throwsWhenSurahMissing() {
        when(surahRepository.findByRank(new SurahRank(2))).thenReturn(Optional.empty());

        assertThrows(SurahNotFoundException.class,
                () -> useCase.execute(new SurahRank(2), PageRequest.of(0, 10)));
    }

    private List<Ayah> ayahs(SurahId surahId, int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(rank -> new Ayah(
                        new AyahId(UUID.randomUUID()),
                        new AyahContent("content " + rank),
                        surahId,
                        new AyahRankInSurah(rank),
                        new PageNumber(1)
                ))
                .toList();
    }
}
