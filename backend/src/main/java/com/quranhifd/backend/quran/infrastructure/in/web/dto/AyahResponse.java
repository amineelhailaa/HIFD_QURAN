package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.AyahResult;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Representation of an Ayah")
public record AyahResponse(
        @Schema(description = "Unique identifier of the Ayah", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID id,

        @Schema(description = "Unique identifier of the Surah this Ayah belongs to", example = "987f6543-e89b-12d3-a456-426614174000")
        UUID surahId,

        @Schema(description = "Rank/number of the Ayah within its Surah", example = "1")
        int rankInSurah,

        @Schema(description = "The Arabic text content of the Ayah", example = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ")
        String content,

        @Schema(description = "The page number in the Mushaf (1-604) where this Ayah is located", example = "1")
        int pageNumber
) {
    public static AyahResponse from(AyahResult result) {
        return new AyahResponse(
                result.id(),
                result.surahId(),
                result.rankInSurah(),
                result.content(),
                result.pageNumber()
        );
    }
}
