package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.StreakResult;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Information about the student's study streak activity")
public record StreakResponse(
        @Schema(description = "Number of consecutive active study days currently", example = "5")
        int currentStreak,

        @Schema(description = "All-time longest active study streak in days", example = "12")
        int longestStreak,

        @Schema(description = "The last date the student finished a study session (null if never)", example = "2026-06-23", nullable = true)
        LocalDate lastActiveDate,

        @Schema(description = "Flag indicating if the student completed a study session today", example = "true")
        boolean completedToday
) {
    public static StreakResponse from(StreakResult result) {
        return new StreakResponse(
                result.currentStreak(),
                result.longestStreak(),
                result.lastActiveDate(),
                result.completedToday()
        );
    }
}
