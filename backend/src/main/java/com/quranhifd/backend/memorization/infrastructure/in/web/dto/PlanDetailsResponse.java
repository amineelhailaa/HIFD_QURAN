package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.PlanDetailsResult;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Detailed details of a memorization plan")
public record PlanDetailsResponse(
        @Schema(description = "Unique identifier of the plan", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID planId,

        @Schema(description = "Current lifecycle status of the plan", example = "ACTIVE")
        PlanStatus status,

        @Schema(description = "Memorization direction", example = "FRONT_TO_BACK")
        Direction direction,

        @Schema(description = "Selected reciter identifier", example = "987f6543-e89b-12d3-a456-426614174000")
        UUID reciterId,

        @Schema(description = "Configured number of Ayahs grouped per block", example = "5")
        int ayahsPerBlock,

        @Schema(description = "Configured number of blocks studied per session", example = "3")
        int blocksPerSession,

        @Schema(description = "Current Surah rank (ID) the student is working on", example = "2", nullable = true)
        Integer currentSurahRank,

        @Schema(description = "Current Ayah rank within the Surah the student is working on", example = "142", nullable = true)
        Integer currentAyahRank,

        @Schema(description = "Total number of Ayahs fully memorized in this plan", example = "25")
        int totalMemorized,

        @Schema(description = "Total number of Ayahs skipped in this plan", example = "0")
        int totalSkipped,

        @Schema(description = "Timestamp when the plan was created", example = "2026-06-24T02:40:00")
        LocalDateTime createdAt
) {
    public static PlanDetailsResponse from(PlanDetailsResult result) {
        return new PlanDetailsResponse(
                result.planId(),
                result.status(),
                result.direction(),
                result.reciterId(),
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
