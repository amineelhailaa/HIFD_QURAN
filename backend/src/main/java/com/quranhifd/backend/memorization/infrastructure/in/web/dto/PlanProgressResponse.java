package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Progress tracking information for a memorization plan")
public record PlanProgressResponse(
        @Schema(description = "Unique identifier of the plan", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID planId,

        @Schema(description = "Lifecycle status of the plan", example = "ACTIVE")
        PlanStatus status,

        @Schema(description = "Total number of Ayahs memorized under this plan", example = "25")
        int totalMemorized,

        @Schema(description = "Total number of Ayahs explicitly skipped", example = "0")
        int totalSkipped,

        @Schema(description = "The rank of the Surah current progress is on", example = "2", nullable = true)
        Integer currentSurahRank,

        @Schema(description = "The rank of the Ayah current progress is on", example = "142", nullable = true)
        Integer currentAyahRank,

        @Schema(description = "Number of Ayahs remaining to be memorized", example = "6211")
        int remainingAyahs,

        @Schema(description = "Completion percentage of the plan (0.0 to 100.0)", example = "0.4")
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
