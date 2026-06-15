package com.quranhifd.backend.quran.application.dto;

import java.util.List;

public record SurahDetailsResult(
        SurahSummaryResult surah,
        List<AyahResult> ayahs
) {
    public SurahDetailsResult {
        ayahs = List.copyOf(ayahs);
    }
}
