package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quranhifd.backend.identity.application.port.in.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.dto.BlockResult;
import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.application.exception.SessionNotFoundException;
import com.quranhifd.backend.memorization.application.port.in.command.AbandonSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.AdvanceBlockPhaseUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.CompleteSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetSessionDetailsUseCase;
import com.quranhifd.backend.memorization.domain.exception.InvalidPhaseTransitionException;
import com.quranhifd.backend.memorization.domain.exception.SessionStaleException;
import com.quranhifd.backend.memorization.domain.values.BlockId;
import com.quranhifd.backend.memorization.domain.values.BlockPhase;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;
import com.quranhifd.backend.memorization.infrastructure.in.web.exception.MemorizationExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MemorizationSessionControllerTest {

    private final AdvanceBlockPhaseUseCase advanceBlockPhaseUseCase = mock(AdvanceBlockPhaseUseCase.class);
    private final CompleteSessionUseCase completeSessionUseCase = mock(CompleteSessionUseCase.class);
    private final AbandonSessionUseCase abandonSessionUseCase = mock(AbandonSessionUseCase.class);
    private final GetSessionDetailsUseCase getSessionDetailsUseCase = mock(GetSessionDetailsUseCase.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockMvc mockMvc;

    private final UUID studentUuid = UUID.randomUUID();
    private final UUID sessionUuid = UUID.randomUUID();
    private final UUID blockUuid = UUID.randomUUID();
    private final UUID planUuid = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        when(currentUserProvider.currentUserId()).thenReturn(studentUuid);
        MemorizationSessionController controller = new MemorizationSessionController(
                advanceBlockPhaseUseCase, completeSessionUseCase, abandonSessionUseCase, getSessionDetailsUseCase, currentUserProvider
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new MemorizationExceptionHandler())
                .build();
    }

    @Test
    void advanceBlockPhaseReturns200() throws Exception {
        BlockResult block = new BlockResult(blockUuid, List.of(), BlockPhase.PRACTICE, 1, false);
        when(advanceBlockPhaseUseCase.execute(any(), eq(new SessionId(sessionUuid)), eq(new BlockId(blockUuid)), eq(BlockPhase.PRACTICE)))
                .thenReturn(block);

        String body = objectMapper.writeValueAsString(Map.of("targetPhase", "PRACTICE"));

        mockMvc.perform(patch("/api/v1/memorization/sessions/" + sessionUuid + "/blocks/" + blockUuid + "/phase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blockId").value(blockUuid.toString()))
                .andExpect(jsonPath("$.phase").value("PRACTICE"));
    }

    @Test
    void advanceBlockPhaseReturns404WhenSessionNotFound() throws Exception {
        when(advanceBlockPhaseUseCase.execute(any(), any(), any(), any()))
                .thenThrow(new SessionNotFoundException(new SessionId(sessionUuid)));

        String body = objectMapper.writeValueAsString(Map.of("targetPhase", "PRACTICE"));

        mockMvc.perform(patch("/api/v1/memorization/sessions/" + sessionUuid + "/blocks/" + blockUuid + "/phase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("SESSION_NOT_FOUND"));
    }

    @Test
    void advanceBlockPhaseReturns409WhenInvalidTransition() throws Exception {
        when(advanceBlockPhaseUseCase.execute(any(), any(), any(), any()))
                .thenThrow(new InvalidPhaseTransitionException(BlockPhase.LEARN, BlockPhase.COMPLETED));

        String body = objectMapper.writeValueAsString(Map.of("targetPhase", "COMPLETED"));

        mockMvc.perform(patch("/api/v1/memorization/sessions/" + sessionUuid + "/blocks/" + blockUuid + "/phase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_PHASE_TRANSITION"));
    }

    @Test
    void completeSessionReturns204() throws Exception {
        doNothing().when(completeSessionUseCase).execute(any(), eq(new SessionId(sessionUuid)));

        mockMvc.perform(post("/api/v1/memorization/sessions/" + sessionUuid + "/complete"))
                .andExpect(status().isNoContent());
    }

    @Test
    void completeSessionReturns404WhenSessionNotFound() throws Exception {
        doThrow(new SessionNotFoundException(new SessionId(sessionUuid)))
                .when(completeSessionUseCase).execute(any(), any());

        mockMvc.perform(post("/api/v1/memorization/sessions/" + sessionUuid + "/complete"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("SESSION_NOT_FOUND"));
    }

    @Test
    void completeSessionReturns409WhenStale() throws Exception {
        doThrow(new SessionStaleException(new SessionId(sessionUuid), new PlanId(planUuid), 1L, 2L))
                .when(completeSessionUseCase).execute(any(), any());

        mockMvc.perform(post("/api/v1/memorization/sessions/" + sessionUuid + "/complete"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SESSION_STALE"));
    }

    @Test
    void getSessionReturns200() throws Exception {
        SessionResult session = new SessionResult(sessionUuid, planUuid, SessionStatus.IN_PROGRESS, List.of());
        when(getSessionDetailsUseCase.execute(any(), eq(new SessionId(sessionUuid)))).thenReturn(session);

        mockMvc.perform(get("/api/v1/memorization/sessions/" + sessionUuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(sessionUuid.toString()))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void getSessionReturns404WhenNotFound() throws Exception {
        when(getSessionDetailsUseCase.execute(any(), any()))
                .thenThrow(new SessionNotFoundException(new SessionId(sessionUuid)));

        mockMvc.perform(get("/api/v1/memorization/sessions/" + sessionUuid))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("SESSION_NOT_FOUND"));
    }
}
