package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.dto.*;
import com.quranhifd.backend.memorization.application.port.in.query.GetMemorizationDashboardUseCase;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;
import com.quranhifd.backend.memorization.infrastructure.in.web.exception.MemorizationExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MemorizationDashboardControllerTest {

    private final GetMemorizationDashboardUseCase getMemorizationDashboardUseCase =
            mock(GetMemorizationDashboardUseCase.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);

    private MockMvc mockMvc;

    private final UUID studentUuid = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        when(currentUserProvider.currentUserId()).thenReturn(studentUuid);
        MemorizationDashboardController controller = new MemorizationDashboardController(
                getMemorizationDashboardUseCase, currentUserProvider
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new MemorizationExceptionHandler())
                .build();
    }

    @Test
    void dashboardReturnsFullAggregate() throws Exception {
        UUID planUuid = UUID.randomUUID();
        UUID sessionUuid = UUID.randomUUID();
        UUID lastSessionUuid = UUID.randomUUID();
        LocalDateTime completedAt = LocalDateTime.of(2026, 6, 30, 18, 30);
        var plan = new PlanSummaryResult(planUuid, PlanStatus.IN_PROGRESS, Direction.FRONT_TO_BACK, UUID.randomUUID(), 5, 3, 2, 15, LocalDateTime.now());
        var progress = new PlanProgressResult(planUuid, PlanStatus.IN_PROGRESS, 120, 15, 3, 20, 6101, 1.93);
        var session = new SessionResult(sessionUuid, planUuid, SessionStatus.IN_PROGRESS, null, List.of());
        var lastSession = new SessionResult(lastSessionUuid, planUuid, SessionStatus.FINISHED, completedAt, List.of());
        var streak = new DashboardStreakResult(
                5,
                12,
                LocalDate.of(2026, 6, 21),
                true,
                List.of(LocalDate.of(2026, 6, 20), LocalDate.of(2026, 6, 21))
        );
        when(getMemorizationDashboardUseCase.execute(any()))
                .thenReturn(new DashboardResult(
                        Optional.of(plan),
                        Optional.of(progress),
                        Optional.of(session),
                        Optional.of(lastSession),
                        streak
                ));

        mockMvc.perform(get("/api/v1/memorization/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activePlan.planId").value(planUuid.toString()))
                .andExpect(jsonPath("$.progress.totalMemorized").value(120))
                .andExpect(jsonPath("$.activeSession.sessionId").value(sessionUuid.toString()))
                .andExpect(jsonPath("$.lastSession.sessionId").value(lastSessionUuid.toString()))
                .andExpect(jsonPath("$.lastSession.completedAt").value("2026-06-30T18:30:00"))
                .andExpect(jsonPath("$.streak.currentStreak").value(5))
                .andExpect(jsonPath("$.streak.recentActivityDates[0]").value("2026-06-20"))
                .andExpect(jsonPath("$.streak.recentActivityDates[1]").value("2026-06-21"));
    }

    @Test
    void dashboardReturnsNullsWhenNoActivePlan() throws Exception {
        var streak = new DashboardStreakResult(0, 0, null, false, List.of());
        when(getMemorizationDashboardUseCase.execute(any()))
                .thenReturn(new DashboardResult(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), streak));

        mockMvc.perform(get("/api/v1/memorization/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activePlan").doesNotExist())
                .andExpect(jsonPath("$.activeSession").doesNotExist())
                .andExpect(jsonPath("$.lastSession").doesNotExist())
                .andExpect(jsonPath("$.streak.currentStreak").value(0));
    }
}
