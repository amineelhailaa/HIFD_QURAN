package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;
import com.quranhifd.backend.quran.application.port.in.ListSurahsUseCase;
import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListSurahsUseCaseImpl implements ListSurahsUseCase {

    private final SurahRepository surahRepository;

    public ListSurahsUseCaseImpl(SurahRepository surahRepository) {
        this.surahRepository = surahRepository;
    }

    @Override
    public Page<SurahSummaryResult> execute(Pageable pageable) {
        List<SurahSummaryResult> all = surahRepository.findAll()
                .stream()
                .map(this::toResult)
                .toList();

        int from = (int) Math.min(pageable.getOffset(), all.size());
        int to = Math.min(from + pageable.getPageSize(), all.size());
        return new PageImpl<>(all.subList(from, to), pageable, all.size());
    }

    private SurahSummaryResult toResult(Surah surah) {
        return new SurahSummaryResult(
                surah.getSurahId().surahId(),
                surah.getSurahRank().value(),
                surah.getSurahName(),
                surah.getSurahAyahCount().value()
        );
    }
}
