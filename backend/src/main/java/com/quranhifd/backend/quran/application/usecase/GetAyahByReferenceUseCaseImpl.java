package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.dto.AyahDetailsResult;
import com.quranhifd.backend.quran.application.dto.AyahResult;
import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;
import com.quranhifd.backend.quran.application.exception.AyahNotFoundException;
import com.quranhifd.backend.quran.application.exception.QuranDataIntegrityException;
import com.quranhifd.backend.quran.application.port.in.GetAyahByReferenceUseCase;
import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.repository.AyahRepository;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import org.springframework.stereotype.Service;

@Service
public class GetAyahByReferenceUseCaseImpl implements GetAyahByReferenceUseCase {

    private final AyahRepository ayahRepository;
    private final SurahRepository surahRepository;

    public GetAyahByReferenceUseCaseImpl(AyahRepository ayahRepository, SurahRepository surahRepository) {
        this.ayahRepository = ayahRepository;
        this.surahRepository = surahRepository;
    }

    @Override
    public AyahDetailsResult execute(SurahRank surahRank, AyahRankInSurah ayahRankInSurah) {
        Ayah ayah = ayahRepository.findBySurahRankAndRankInSurah(surahRank, ayahRankInSurah)
                .orElseThrow(() -> new AyahNotFoundException(surahRank, ayahRankInSurah));
        Surah surah = surahRepository.findById(ayah.getSurahId())
                .orElseThrow(() -> new QuranDataIntegrityException(
                        ayah.getAyahId(),
                        ayah.getSurahId()
                ));

        return new AyahDetailsResult(toAyahResult(ayah), toSurahSummary(surah));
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
