package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.dto.AyahResult;
import com.quranhifd.backend.quran.application.dto.SurahDetailsResult;
import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;
import com.quranhifd.backend.quran.application.exception.SurahNotFoundException;
import com.quranhifd.backend.quran.application.port.in.GetSurahDetailsUseCase;
import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.repository.AyahRepository;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetSurahDetailsUseCaseImpl implements GetSurahDetailsUseCase {

    private final SurahRepository surahRepository;
    private final AyahRepository ayahRepository;

    public GetSurahDetailsUseCaseImpl(
            SurahRepository surahRepository,
            AyahRepository ayahRepository
    ) {
        this.surahRepository = surahRepository;
        this.ayahRepository = ayahRepository;
    }

    @Override
    public SurahDetailsResult execute(SurahRank surahRank, Pageable pageable) {
        Surah surah = surahRepository.findByRank(surahRank)
                .orElseThrow(() -> new SurahNotFoundException(surahRank));
        List<AyahResult> allAyahs = ayahRepository.findBySurahId(surah.getSurahId())
                .stream()
                .map(this::toAyahResult)
                .toList();

        int from = (int) Math.min(pageable.getOffset(), allAyahs.size());
        int to = Math.min(from + pageable.getPageSize(), allAyahs.size());
        Page<AyahResult> ayahs = new PageImpl<>(allAyahs.subList(from, to), pageable, allAyahs.size());

        return new SurahDetailsResult(toSurahSummary(surah), ayahs);
    }

    private AyahResult toAyahResult(Ayah ayah) {
        return new AyahResult(
                ayah.getAyahId().ayahId(),
                ayah.getSurahId().surahId(),
                ayah.getAyahRankInSurah().value(),
                ayah.getAyahContent().value(),
                ayah.getPageNumber().value()
        );
    }

    private SurahSummaryResult toSurahSummary(Surah surah) {
        return new SurahSummaryResult(
                surah.getSurahId().surahId(),
                surah.getSurahRank().value(),
                surah.getSurahName(),
                surah.getSurahAyahCount().value()
        );
    }
}
