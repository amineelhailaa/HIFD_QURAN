package com.quranhifd.backend.memorization.application.dto;

import java.util.Optional;

public record DashboardResult(
        Optional<PlanSummaryResult> activePlan,
        Optional<PlanProgressResult> progress,
        Optional<SessionResult> activeSession,
        Optional<SessionResult> lastSession,
        DashboardStreakResult streak
) { }
