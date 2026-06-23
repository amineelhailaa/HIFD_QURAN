package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.DashboardResult;

public record DashboardResponse(
        PlanSummaryResponse activePlan,
        PlanProgressResponse progress,
        SessionResponse activeSession,
        StreakResponse streak
) {
    public static DashboardResponse from(DashboardResult result) {
        return new DashboardResponse(
                result.activePlan().map(PlanSummaryResponse::from).orElse(null),
                result.progress().map(PlanProgressResponse::from).orElse(null),
                result.activeSession().map(SessionResponse::from).orElse(null),
                StreakResponse.from(result.streak())
        );
    }
}