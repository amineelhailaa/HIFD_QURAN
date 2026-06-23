package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;

import java.util.UUID;

public record SurahSummaryResponse(
        UUID id,
        int rank,
        String name,
        int ayahCount
) {
    public static SurahSummaryResponse from(SurahSummaryResult result) {
        return new SurahSummaryResponse(
                result.id(),
                result.rank(),
                result.name(),
                result.ayahCount()
        );
    }
}
