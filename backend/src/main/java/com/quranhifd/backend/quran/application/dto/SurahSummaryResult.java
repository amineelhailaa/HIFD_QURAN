package com.quranhifd.backend.quran.application.dto;

import java.util.UUID;

public record SurahSummaryResult(
        UUID id,
        int rank,
        String name,
        int ayahCount
) {
}
