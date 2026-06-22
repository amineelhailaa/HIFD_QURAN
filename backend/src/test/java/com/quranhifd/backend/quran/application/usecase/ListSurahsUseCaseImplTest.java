package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;
import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import com.quranhifd.backend.quran.domain.values.SurahAyahCount;
import com.quranhifd.backend.quran.domain.values.SurahId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListSurahsUseCaseImplTest {

    private final SurahRepository surahRepository = mock(SurahRepository.class);
    private final ListSurahsUseCaseImpl useCase = new ListSurahsUseCaseImpl(surahRepository);

    @Test
    void pagesTheFullSurahCatalog() {
        when(surahRepository.findAll()).thenReturn(surahs(25));

        Page<SurahSummaryResult> firstPage = useCase.execute(PageRequest.of(0, 12));

        assertEquals(12, firstPage.getContent().size());
        assertEquals(25, firstPage.getTotalElements());
        assertEquals(3, firstPage.getTotalPages());
        assertEquals(1, firstPage.getContent().get(0).rank());
    }

    @Test
    void returnsTrailingPartialPage() {
        when(surahRepository.findAll()).thenReturn(surahs(25));

        Page<SurahSummaryResult> lastPage = useCase.execute(PageRequest.of(2, 12));

        assertEquals(1, lastPage.getContent().size());
        assertEquals(25, lastPage.getContent().get(0).rank());
    }

    @Test
    void returnsEmptyContentWhenPageBeyondData() {
        when(surahRepository.findAll()).thenReturn(surahs(5));

        Page<SurahSummaryResult> page = useCase.execute(PageRequest.of(9, 12));

        assertEquals(0, page.getContent().size());
        assertEquals(5, page.getTotalElements());
    }

    private List<Surah> surahs(int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(rank -> new Surah(
                        new SurahId(UUID.randomUUID()),
                        new SurahRank(rank),
                        "Surah " + rank,
                        new SurahAyahCount(7)
                ))
                .toList();
    }
}
