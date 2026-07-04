package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.DashboardStreakResult;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "Dashboard streak summary with recent activity dates for the visible week")
public record DashboardStreakResponse(
        @Schema(description = "Number of consecutive active study days currently", example = "5")
        int currentStreak,

        @Schema(description = "All-time longest active study streak in days", example = "12")
        int longestStreak,

        @Schema(description = "The last date the student finished a study session (null if never)", example = "2026-06-23", nullable = true)
        LocalDate lastActiveDate,

        @Schema(description = "Flag indicating if the student completed a study session today", example = "true")
        boolean completedToday,

        @Schema(description = "Activity dates in the dashboard's recent seven-day window")
        List<LocalDate> recentActivityDates
) {
    public static DashboardStreakResponse from(DashboardStreakResult result) {
        return new DashboardStreakResponse(
                result.currentStreak(),
                result.longestStreak(),
                result.lastActiveDate(),
                result.completedToday(),
                result.recentActivityDates()
        );
    }
}
