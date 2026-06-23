package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record PlanSummaryResponse(
        UUID planId,
        PlanStatus status,
        Direction direction,
        Integer currentSurahRank,
        Integer currentAyahRank,
        LocalDateTime createdAt
) {
    public static PlanSummaryResponse from(PlanSummaryResult result) {
        return new PlanSummaryResponse(
                result.planId(),
                result.status(),
                result.direction(),
                result.currentSurahRank(),
                result.currentAyahRank(),
                result.createdAt()
        );
    }
}