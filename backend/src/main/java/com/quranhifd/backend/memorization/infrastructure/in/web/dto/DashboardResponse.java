package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.DashboardResult;
import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.application.dto.StreakResult;

public record DashboardResponse(
        PlanSummaryResult activePlan,
        PlanProgressResult progress,
        SessionResponse activeSession,
        StreakResult streak
) {
    public static DashboardResponse from(DashboardResult result) {
        return new DashboardResponse(
                result.activePlan().orElse(null),
                result.progress().orElse(null),
                result.activeSession().map(SessionResponse::from).orElse(null),
                result.streak()
        );
    }
}
