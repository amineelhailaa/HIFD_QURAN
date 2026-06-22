package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.dto.AyahResult;
import com.quranhifd.backend.quran.application.port.in.SearchAyahsUseCase;
import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.repository.AyahRepository;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchAyahsUseCaseImpl implements SearchAyahsUseCase {

    private final AyahRepository ayahRepository;

    public SearchAyahsUseCaseImpl(AyahRepository ayahRepository) {
        this.ayahRepository = ayahRepository;
    }

    @Override
    public Page<AyahResult> execute(String query, Integer surahRank, int page, int size) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("search query must not be blank");
        }
        if (page < 0) {
            throw new IllegalArgumentException("page must not be negative");
        }
        if (size < 1) {
            throw new IllegalArgumentException("size must be positive");
        }

        String trimmed = query.trim();

        List<AyahResult> content;
        long total;
        if (surahRank == null) {
            content = ayahRepository.searchByContent(trimmed, page, size)
                    .stream()
                    .map(this::toAyahResult)
                    .toList();
            total = ayahRepository.countByContent(trimmed);
        } else {
            SurahRank rank = new SurahRank(surahRank);
            content = ayahRepository.searchByContentAndSurahRank(trimmed, rank, page, size)
                    .stream()
                    .map(this::toAyahResult)
                    .toList();
            total = ayahRepository.countByContentAndSurahRank(trimmed, rank);
        }

        return new PageImpl<>(content, PageRequest.of(page, size), total);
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
