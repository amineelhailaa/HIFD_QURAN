package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.*;
import com.quranhifd.backend.memorization.application.port.in.query.*;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetMemorizationDashboardUseCaseImpl implements GetMemorizationDashboardUseCase {

    private final GetActivePlanUseCase getActivePlanUseCase;
    private final GetPlanProgressUseCase getPlanProgressUseCase;
    private final GetActiveSessionUseCase getActiveSessionUseCase;
    private final GetStudentStreakUseCase getStudentStreakUseCase;

    public GetMemorizationDashboardUseCaseImpl(GetActivePlanUseCase getActivePlanUseCase,
                                               GetPlanProgressUseCase getPlanProgressUseCase,
                                               GetActiveSessionUseCase getActiveSessionUseCase,
                                               GetStudentStreakUseCase getStudentStreakUseCase) {
        this.getActivePlanUseCase = getActivePlanUseCase;
        this.getPlanProgressUseCase = getPlanProgressUseCase;
        this.getActiveSessionUseCase = getActiveSessionUseCase;
        this.getStudentStreakUseCase = getStudentStreakUseCase;
    }

    @Override
    public DashboardResult execute(StudentId studentId) {
        Optional<PlanSummaryResult> activePlan = getActivePlanUseCase.execute(studentId);
        StreakResult streak = getStudentStreakUseCase.execute(studentId);

        Optional<PlanProgressResult> progress = activePlan
                .map(plan -> getPlanProgressUseCase.execute(studentId, new PlanId(plan.planId())));
        Optional<SessionResult> activeSession = activePlan
                .flatMap(plan -> getActiveSessionUseCase.execute(studentId, new PlanId(plan.planId())));

        return new DashboardResult(activePlan, progress, activeSession, streak);
    }
}
