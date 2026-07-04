package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.dto.StreakResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetStreakHistoryUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetStudentStreakUseCase;
import com.quranhifd.backend.memorization.infrastructure.in.web.exception.MemorizationExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MemorizationStreakControllerTest {

    private final GetStudentStreakUseCase getStudentStreakUseCase = mock(GetStudentStreakUseCase.class);
    private final GetStreakHistoryUseCase getStreakHistoryUseCase = mock(GetStreakHistoryUseCase.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);

    private MockMvc mockMvc;

    private final UUID studentUuid = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        when(currentUserProvider.currentUserId()).thenReturn(studentUuid);
        MemorizationStreakController controller = new MemorizationStreakController(
                getStudentStreakUseCase, getStreakHistoryUseCase, currentUserProvider
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new MemorizationExceptionHandler())
                .build();
    }

    @Test
    void getStreakReturns200WithShape() throws Exception {
        StreakResult streak = new StreakResult(5, 12, LocalDate.of(2026, 6, 21), true);
        when(getStudentStreakUseCase.execute(any())).thenReturn(streak);

        mockMvc.perform(get("/api/v1/memorization/streak"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentStreak").value(5))
                .andExpect(jsonPath("$.longestStreak").value(12))
                .andExpect(jsonPath("$.lastActiveDate").value("2026-06-21"))
                .andExpect(jsonPath("$.completedToday").value(true));
    }

    @Test
    void getStreakReturns200WithNullLastActiveDateWhenNoSessions() throws Exception {
        StreakResult streak = new StreakResult(0, 0, null, false);
        when(getStudentStreakUseCase.execute(any())).thenReturn(streak);

        mockMvc.perform(get("/api/v1/memorization/streak"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentStreak").value(0))
                .andExpect(jsonPath("$.completedToday").value(false))
                .andExpect(jsonPath("$.lastActiveDate").doesNotExist());
    }
}
