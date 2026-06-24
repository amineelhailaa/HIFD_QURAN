package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Summary representation of a Surah")
public record SurahSummaryResponse(
        @Schema(description = "Unique identifier of the Surah", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID id,

        @Schema(description = "Rank/number of the Surah (1-114)", example = "1")
        int rank,

        @Schema(description = "Transliterated name of the Surah", example = "Al-Fatihah")
        String name,

        @Schema(description = "Total number of Ayahs in this Surah", example = "7")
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
