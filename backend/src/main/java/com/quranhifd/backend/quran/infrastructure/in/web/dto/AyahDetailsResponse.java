package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.AyahDetailsResult;

public record AyahDetailsResponse(
        AyahResponse ayah,
        SurahSummaryResponse surah
) {
    public static AyahDetailsResponse from(AyahDetailsResult result) {
        return new AyahDetailsResponse(
                AyahResponse.from(result.ayah()),
                SurahSummaryResponse.from(result.surah())
        );
    }
}
