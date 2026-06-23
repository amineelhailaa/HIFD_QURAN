package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.PlanDetailsResult;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record PlanDetailsResponse(
        UUID planId,
        PlanStatus status,
        Direction direction,
        int ayahsPerBlock,
        int blocksPerSession,
        Integer currentSurahRank,
        Integer currentAyahRank,
        int totalMemorized,
        int totalSkipped,
        LocalDateTime createdAt
) {
    public static PlanDetailsResponse from(PlanDetailsResult result) {
        return new PlanDetailsResponse(
                result.planId(),
                result.status(),
                result.direction(),
                result.ayahsPerBlock(),
                result.blocksPerSession(),
                result.currentSurahRank(),
                result.currentAyahRank(),
                result.totalMemorized(),
                result.totalSkipped(),
                result.createdAt()
        );
    }
}
