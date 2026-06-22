package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.AyahResult;
import com.quranhifd.backend.quran.application.dto.SurahDetailsResult;
import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;

public record SurahDetailsResponse(
        SurahSummaryResult surah,
        PagedResponse<AyahResult> ayahs
) {
    public static SurahDetailsResponse from(SurahDetailsResult result) {
        return new SurahDetailsResponse(
                result.surah(),
                PagedResponse.from(result.ayahs())
        );
    }
}
