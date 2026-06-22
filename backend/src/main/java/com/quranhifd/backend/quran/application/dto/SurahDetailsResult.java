package com.quranhifd.backend.quran.application.dto;

import org.springframework.data.domain.Page;

public record SurahDetailsResult(
        SurahSummaryResult surah,
        Page<AyahResult> ayahs
) {
}
