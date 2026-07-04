package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.DashboardResult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Aggregated student dashboard overview")
public record DashboardResponse(
        @Schema(description = "Details of the currently active plan (null if no active plan exists)", nullable = true)
        PlanSummaryResponse activePlan,

        @Schema(description = "Progress metrics of the active plan (null if no active plan exists)", nullable = true)
        PlanProgressResponse progress,

        @Schema(description = "Details of the currently active study session (null if no active session exists)", nullable = true)
        SessionResponse activeSession,

        @Schema(description = "Most recent completed study session for the active plan (null if none exists)", nullable = true)
        SessionResponse lastSession,

        @Schema(description = "Student's current memorization streak statistics")
        DashboardStreakResponse streak
) {
    public static DashboardResponse from(DashboardResult result) {
        return new DashboardResponse(
                result.activePlan().map(PlanSummaryResponse::from).orElse(null),
                result.progress().map(PlanProgressResponse::from).orElse(null),
                result.activeSession().map(SessionResponse::from).orElse(null),
                result.lastSession().map(SessionResponse::from).orElse(null),
                DashboardStreakResponse.from(result.streak())
        );
    }
}
