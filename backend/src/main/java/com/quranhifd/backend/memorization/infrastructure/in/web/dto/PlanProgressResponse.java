package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;

import java.util.UUID;

public record PlanProgressResponse(
        UUID planId,
        PlanStatus status,
        int totalMemorized,
        int totalSkipped,
        Integer currentSurahRank,
        Integer currentAyahRank,
        int remainingAyahs,
        double completionPct
) {
    public static PlanProgressResponse from(PlanProgressResult result) {
        return new PlanProgressResponse(
                result.planId(),
                result.status(),
                result.totalMemorized(),
                result.totalSkipped(),
                result.currentSurahRank(),
                result.currentAyahRank(),
                result.remainingAyahs(),
                result.completionPct()
        );
    }
}
