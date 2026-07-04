package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.memorization.application.port.in.query.AdminGetStudentProgressUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.AdminGetStudentStreakUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.AdminListStudentPlansUseCase;
import com.quranhifd.backend.memorization.infrastructure.in.web.exception.MemorizationExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdminMemorizationControllerTest {
    private final AdminListStudentPlansUseCase listPlansUseCase = mock(AdminListStudentPlansUseCase.class);
    private final AdminGetStudentStreakUseCase getStreakUseCase = mock(AdminGetStudentStreakUseCase.class);
    private final AdminGetStudentProgressUseCase getProgressUseCase = mock(AdminGetStudentProgressUseCase.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AdminMemorizationController controller = new AdminMemorizationController(
                listPlansUseCase, getStreakUseCase, getProgressUseCase
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new MemorizationExceptionHandler())
                .build();
    }

    @Test
    void listPlansReturns200() throws Exception {
        UUID studentId = UUID.randomUUID();
        when(listPlansUseCase.execute(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/admin/students/" + studentId + "/memorization/plans"))
                .andExpect(status().isOk());
    }
}
