package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.dto.AyahResult;
import com.quranhifd.backend.quran.application.port.in.ListAyahsByPageUseCase;
import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.repository.AyahRepository;
import com.quranhifd.backend.quran.domain.values.PageNumber;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListAyahsByPageUseCaseImpl implements ListAyahsByPageUseCase {

    private final AyahRepository ayahRepository;

    public ListAyahsByPageUseCaseImpl(AyahRepository ayahRepository) {
        this.ayahRepository = ayahRepository;
    }

    @Override
    public List<AyahResult> execute(PageNumber pageNumber) {
        return ayahRepository.findByPageNumber(pageNumber)
                .stream()
                .map(this::toAyahResult)
                .toList();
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
}
