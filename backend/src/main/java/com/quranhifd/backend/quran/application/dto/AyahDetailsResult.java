package com.quranhifd.backend.quran.application.dto;

public record AyahDetailsResult(
        AyahResult ayah,
        SurahSummaryResult surah
) {
}
