package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.SurahDetailsResult;

public record SurahDetailsResponse(
        SurahSummaryResponse surah,
        PagedResponse<AyahResponse> ayahs
) {
    public static SurahDetailsResponse from(SurahDetailsResult result) {
        return new SurahDetailsResponse(
                SurahSummaryResponse.from(result.surah()),
                PagedResponse.from(result.ayahs().map(AyahResponse::from))
        );
    }
}
