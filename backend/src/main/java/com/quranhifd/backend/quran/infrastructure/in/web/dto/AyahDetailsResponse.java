package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.AyahDetailsResult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Detailed representation of an Ayah including its parent Surah's summary metadata")
public record AyahDetailsResponse(
        @Schema(description = "The details of the Ayah itself")
        AyahResponse ayah,

        @Schema(description = "Summary metadata of the Surah this Ayah belongs to")
        SurahSummaryResponse surah
) {
    public static AyahDetailsResponse from(AyahDetailsResult result) {
        return new AyahDetailsResponse(
                AyahResponse.from(result.ayah()),
                SurahSummaryResponse.from(result.surah())
        );
    }
}
