package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;
import com.quranhifd.backend.quran.application.port.in.ListSurahsUseCase;
import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListSurahsUseCaseImpl implements ListSurahsUseCase {

    private final SurahRepository surahRepository;

    public ListSurahsUseCaseImpl(SurahRepository surahRepository) {
        this.surahRepository = surahRepository;
    }

    @Override
    public List<SurahSummaryResult> execute() {
        return surahRepository.findAll()
                .stream()
                .map(this::toResult)
                .toList();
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
