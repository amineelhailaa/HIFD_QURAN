package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.DashboardResult;
import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.application.dto.StreakResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetActivePlanUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetActiveSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetPlanProgressUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetStudentStreakUseCase;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetMemorizationDashboardUseCaseImplTest {

    private final GetActivePlanUseCase getActivePlanUseCase = mock(GetActivePlanUseCase.class);
    private final GetPlanProgressUseCase getPlanProgressUseCase = mock(GetPlanProgressUseCase.class);
    private final GetActiveSessionUseCase getActiveSessionUseCase = mock(GetActiveSessionUseCase.class);
    private final GetStudentStreakUseCase getStudentStreakUseCase = mock(GetStudentStreakUseCase.class);

    private final GetMemorizationDashboardUseCaseImpl useCase = new GetMemorizationDashboardUseCaseImpl(
            getActivePlanUseCase, getPlanProgressUseCase, getActiveSessionUseCase, getStudentStreakUseCase
    );

    @Test
    void aggregatesAllPartsWhenActivePlanExists() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        UUID planUuid = UUID.randomUUID();
        var plan = new PlanSummaryResult(planUuid, PlanStatus.IN_PROGRESS, Direction.FRONT_TO_BACK, 2, 15, LocalDateTime.now());
        var progress = new PlanProgressResult(planUuid, PlanStatus.IN_PROGRESS, 1, 0, 2, 15, 10, 1.0);
        var session = new SessionResult(UUID.randomUUID(), planUuid, SessionStatus.IN_PROGRESS, List.of());
        var streak = new StreakResult(3, 7, LocalDate.now(), true);

        when(getActivePlanUseCase.execute(studentId)).thenReturn(Optional.of(plan));
        when(getPlanProgressUseCase.execute(any(), any())).thenReturn(progress);
        when(getActiveSessionUseCase.execute(any(), any())).thenReturn(Optional.of(session));
        when(getStudentStreakUseCase.execute(studentId)).thenReturn(streak);

        DashboardResult result = useCase.execute(studentId);

        assertTrue(result.activePlan().isPresent());
        assertTrue(result.progress().isPresent());
        assertTrue(result.activeSession().isPresent());
    }

    @Test
    void skipsProgressAndSessionWhenNoActivePlan() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        var streak = new StreakResult(0, 0, null, false);
        when(getActivePlanUseCase.execute(studentId)).thenReturn(Optional.empty());
        when(getStudentStreakUseCase.execute(studentId)).thenReturn(streak);

        DashboardResult result = useCase.execute(studentId);

        assertFalse(result.activePlan().isPresent());
        assertFalse(result.progress().isPresent());
        assertFalse(result.activeSession().isPresent());
        verify(getPlanProgressUseCase, never()).execute(any(), any());
        verify(getActiveSessionUseCase, never()).execute(any(), any());
    }
}
