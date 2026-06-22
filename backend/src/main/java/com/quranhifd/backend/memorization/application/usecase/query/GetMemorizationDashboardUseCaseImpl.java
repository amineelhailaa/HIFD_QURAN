package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.DashboardResult;
import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.application.dto.StreakResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetActivePlanUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetActiveSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetMemorizationDashboardUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetPlanProgressUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetStudentStreakUseCase;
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
