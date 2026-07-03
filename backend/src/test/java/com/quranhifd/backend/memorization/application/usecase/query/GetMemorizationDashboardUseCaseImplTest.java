package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.*;
import com.quranhifd.backend.memorization.application.port.in.query.GetActivePlanUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetActiveSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetLastCompletedSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetPlanProgressUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetStreakHistoryUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetStudentStreakUseCase;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GetMemorizationDashboardUseCaseImplTest {

    private final GetActivePlanUseCase getActivePlanUseCase = mock(GetActivePlanUseCase.class);
    private final GetPlanProgressUseCase getPlanProgressUseCase = mock(GetPlanProgressUseCase.class);
    private final GetActiveSessionUseCase getActiveSessionUseCase = mock(GetActiveSessionUseCase.class);
    private final GetLastCompletedSessionUseCase getLastCompletedSessionUseCase = mock(GetLastCompletedSessionUseCase.class);
    private final GetStudentStreakUseCase getStudentStreakUseCase = mock(GetStudentStreakUseCase.class);
    private final GetStreakHistoryUseCase getStreakHistoryUseCase = mock(GetStreakHistoryUseCase.class);

    private final GetMemorizationDashboardUseCaseImpl useCase = new GetMemorizationDashboardUseCaseImpl(
            getActivePlanUseCase,
            getPlanProgressUseCase,
            getActiveSessionUseCase,
            getLastCompletedSessionUseCase,
            getStudentStreakUseCase,
            getStreakHistoryUseCase
    );

    @Test
    void aggregatesAllPartsWhenActivePlanExists() {
        UUID studentId = UUID.randomUUID();
        UUID planUuid = UUID.randomUUID();
        var plan = new PlanSummaryResult(planUuid, PlanStatus.IN_PROGRESS, Direction.FRONT_TO_BACK, UUID.randomUUID(), 5, 3, 2, 15, LocalDateTime.now());
        var progress = new PlanProgressResult(planUuid, PlanStatus.IN_PROGRESS, 1, 0, 2, 15, 10, 1.0);
        var session = new SessionResult(UUID.randomUUID(), planUuid, SessionStatus.IN_PROGRESS, null, List.of());
        var lastSession = new SessionResult(UUID.randomUUID(), planUuid, SessionStatus.FINISHED, LocalDateTime.now(), List.of());
        var streak = new StreakResult(3, 7, LocalDate.now(), true);

        when(getActivePlanUseCase.execute(studentId)).thenReturn(Optional.of(plan));
        when(getPlanProgressUseCase.execute(any(), any())).thenReturn(progress);
        when(getActiveSessionUseCase.execute(any(), any())).thenReturn(Optional.of(session));
        when(getLastCompletedSessionUseCase.execute(any(), any())).thenReturn(Optional.of(lastSession));
        when(getStudentStreakUseCase.execute(studentId)).thenReturn(streak);
        when(getStreakHistoryUseCase.execute(any(), any(), any()))
                .thenReturn(List.of(LocalDate.now().minusDays(1), LocalDate.now()));

        DashboardResult result = useCase.execute(studentId);

        assertTrue(result.activePlan().isPresent());
        assertTrue(result.progress().isPresent());
        assertTrue(result.activeSession().isPresent());
        assertTrue(result.lastSession().isPresent());
        assertTrue(result.streak().recentActivityDates().contains(LocalDate.now()));
    }

    @Test
    void leavesLastSessionEmptyWhenNoCompletedSessionExists() {
        UUID studentId = UUID.randomUUID();
        UUID planUuid = UUID.randomUUID();
        var plan = new PlanSummaryResult(planUuid, PlanStatus.IN_PROGRESS, Direction.FRONT_TO_BACK, UUID.randomUUID(), 5, 3, 2, 15, LocalDateTime.now());
        var progress = new PlanProgressResult(planUuid, PlanStatus.IN_PROGRESS, 1, 0, 2, 15, 10, 1.0);
        var streak = new StreakResult(3, 7, LocalDate.now(), true);

        when(getActivePlanUseCase.execute(studentId)).thenReturn(Optional.of(plan));
        when(getPlanProgressUseCase.execute(any(), any())).thenReturn(progress);
        when(getActiveSessionUseCase.execute(any(), any())).thenReturn(Optional.empty());
        when(getLastCompletedSessionUseCase.execute(any(), any())).thenReturn(Optional.empty());
        when(getStudentStreakUseCase.execute(studentId)).thenReturn(streak);
        when(getStreakHistoryUseCase.execute(any(), any(), any())).thenReturn(List.of());

        DashboardResult result = useCase.execute(studentId);

        assertFalse(result.activeSession().isPresent());
        assertFalse(result.lastSession().isPresent());
    }

    @Test
    void skipsProgressAndSessionsWhenNoActivePlan() {
        UUID studentId = UUID.randomUUID();
        var streak = new StreakResult(0, 0, null, false);
        when(getActivePlanUseCase.execute(studentId)).thenReturn(Optional.empty());
        when(getStudentStreakUseCase.execute(studentId)).thenReturn(streak);
        when(getStreakHistoryUseCase.execute(any(), any(), any())).thenReturn(List.of());

        DashboardResult result = useCase.execute(studentId);

        assertFalse(result.activePlan().isPresent());
        assertFalse(result.progress().isPresent());
        assertFalse(result.activeSession().isPresent());
        assertFalse(result.lastSession().isPresent());
        verify(getPlanProgressUseCase, never()).execute(any(), any());
        verify(getActiveSessionUseCase, never()).execute(any(), any());
        verify(getLastCompletedSessionUseCase, never()).execute(any(), any());
    }
}
