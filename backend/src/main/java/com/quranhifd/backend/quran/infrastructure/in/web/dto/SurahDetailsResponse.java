package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.SurahDetailsResult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Detailed representation of a Surah, including its metadata and a paginated list of its Ayahs")
public record SurahDetailsResponse(
        @Schema(description = "Surah metadata summary information")
        SurahSummaryResponse surah,

        @Schema(description = "Paginated list of Ayahs belonging to this Surah")
        PagedResponse<AyahResponse> ayahs
) {
    public static SurahDetailsResponse from(SurahDetailsResult result) {
        return new SurahDetailsResponse(
                SurahSummaryResponse.from(result.surah()),
                PagedResponse.from(result.ayahs().map(AyahResponse::from))
        );
    }
}
