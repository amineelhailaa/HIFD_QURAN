package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.*;
import com.quranhifd.backend.memorization.application.port.in.query.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class GetMemorizationDashboardUseCaseImpl implements GetMemorizationDashboardUseCase {

    private final GetActivePlanUseCase getActivePlanUseCase;
    private final GetPlanProgressUseCase getPlanProgressUseCase;
    private final GetActiveSessionUseCase getActiveSessionUseCase;
    private final GetLastCompletedSessionUseCase getLastCompletedSessionUseCase;
    private final GetStudentStreakUseCase getStudentStreakUseCase;
    private final GetStreakHistoryUseCase getStreakHistoryUseCase;

    public GetMemorizationDashboardUseCaseImpl(GetActivePlanUseCase getActivePlanUseCase,
                                               GetPlanProgressUseCase getPlanProgressUseCase,
                                               GetActiveSessionUseCase getActiveSessionUseCase,
                                               GetLastCompletedSessionUseCase getLastCompletedSessionUseCase,
                                               GetStudentStreakUseCase getStudentStreakUseCase,
                                               GetStreakHistoryUseCase getStreakHistoryUseCase) {
        this.getActivePlanUseCase = getActivePlanUseCase;
        this.getPlanProgressUseCase = getPlanProgressUseCase;
        this.getActiveSessionUseCase = getActiveSessionUseCase;
        this.getLastCompletedSessionUseCase = getLastCompletedSessionUseCase;
        this.getStudentStreakUseCase = getStudentStreakUseCase;
        this.getStreakHistoryUseCase = getStreakHistoryUseCase;
    }

    @Override
    public DashboardResult execute(UUID studentId) {
        Optional<PlanSummaryResult> activePlan = getActivePlanUseCase.execute(studentId);
        StreakResult streak = getStudentStreakUseCase.execute(studentId);
        LocalDate today = LocalDate.now();
        List<LocalDate> recentActivityDates = getStreakHistoryUseCase.execute(
                studentId,
                today.minusDays(6),
                today
        );
        DashboardStreakResult dashboardStreak = DashboardStreakResult.from(streak, recentActivityDates);

        Optional<PlanProgressResult> progress = activePlan
                .map(plan -> getPlanProgressUseCase.execute(studentId, plan.planId()));
        Optional<SessionResult> activeSession = activePlan
                .flatMap(plan -> getActiveSessionUseCase.execute(studentId, plan.planId()));
        Optional<SessionResult> lastSession = activePlan
                .flatMap(plan -> getLastCompletedSessionUseCase.execute(studentId, plan.planId()));

        return new DashboardResult(activePlan, progress, activeSession, lastSession, dashboardStreak);
    }
}
