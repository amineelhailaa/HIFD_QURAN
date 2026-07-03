package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Summary details of a memorization plan")
public record PlanSummaryResponse(
        @Schema(description = "Unique identifier of the plan", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID planId,

        @Schema(description = "Lifecycle status of the plan", example = "ACTIVE")
        PlanStatus status,

        @Schema(description = "Memorization direction", example = "FRONT_TO_BACK")
        Direction direction,

        @Schema(description = "Selected reciter identifier", example = "987f6543-e89b-12d3-a456-426614174000")
        UUID reciterId,

        @Schema(description = "Configured number of Ayahs grouped per block", example = "5")
        int ayahsPerBlock,

        @Schema(description = "Configured number of blocks studied per session", example = "3")
        int blocksPerSession,

        @Schema(description = "The rank of the Surah current progress is on", example = "2", nullable = true)
        Integer currentSurahRank,

        @Schema(description = "The rank of the Ayah current progress is on", example = "142", nullable = true)
        Integer currentAyahRank,

        @Schema(description = "Timestamp when the plan was created", example = "2026-06-24T02:40:00")
        LocalDateTime createdAt
) {
    public static PlanSummaryResponse from(PlanSummaryResult result) {
        return new PlanSummaryResponse(
                result.planId(),
                result.status(),
                result.direction(),
                result.reciterId(),
                result.ayahsPerBlock(),
                result.blocksPerSession(),
                result.currentSurahRank(),
                result.currentAyahRank(),
                result.createdAt()
        );
    }
}
