package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quranhifd.backend.identity.application.port.in.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.dto.PlanDetailsResult;
import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.application.exception.ActivePlanExistsException;
import com.quranhifd.backend.memorization.application.exception.PlanNotFoundException;
import com.quranhifd.backend.memorization.application.port.in.command.ArchivePlanUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.CreatePlanUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.ResetPlanUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.SaveSurahUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.UnsaveSurahUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetActivePlanUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetActiveSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetNextSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetPlanDetailsUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetPlanProgressUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.ListSavedSurahsUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.ListStudentPlansUseCase;
import com.quranhifd.backend.memorization.domain.exception.SaveRejectedException;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.infrastructure.in.web.exception.MemorizationExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MemorizationPlanControllerTest {

    private final CreatePlanUseCase createPlanUseCase = mock(CreatePlanUseCase.class);
    private final ArchivePlanUseCase archivePlanUseCase = mock(ArchivePlanUseCase.class);
    private final ListStudentPlansUseCase listStudentPlansUseCase = mock(ListStudentPlansUseCase.class);
    private final GetActivePlanUseCase getActivePlanUseCase = mock(GetActivePlanUseCase.class);
    private final GetPlanProgressUseCase getPlanProgressUseCase = mock(GetPlanProgressUseCase.class);
    private final ResetPlanUseCase resetPlanUseCase = mock(ResetPlanUseCase.class);
    private final SaveSurahUseCase saveSurahUseCase = mock(SaveSurahUseCase.class);
    private final UnsaveSurahUseCase unsaveSurahUseCase = mock(UnsaveSurahUseCase.class);
    private final GetNextSessionUseCase getNextSessionUseCase = mock(GetNextSessionUseCase.class);
    private final GetPlanDetailsUseCase getPlanDetailsUseCase = mock(GetPlanDetailsUseCase.class);
    private final ListSavedSurahsUseCase listSavedSurahsUseCase = mock(ListSavedSurahsUseCase.class);
    private final GetActiveSessionUseCase getActiveSessionUseCase = mock(GetActiveSessionUseCase.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockMvc mockMvc;

    private final UUID studentUuid = UUID.randomUUID();
    private final UUID planUuid = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        when(currentUserProvider.currentUserId()).thenReturn(studentUuid);
        MemorizationPlanController controller = new MemorizationPlanController(
                createPlanUseCase, archivePlanUseCase, listStudentPlansUseCase, getActivePlanUseCase,
                getPlanProgressUseCase, resetPlanUseCase, saveSurahUseCase,
                unsaveSurahUseCase, getNextSessionUseCase, getPlanDetailsUseCase,
                listSavedSurahsUseCase, getActiveSessionUseCase, currentUserProvider
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new MemorizationExceptionHandler())
                .build();
    }

    @Test
    void createPlanReturns201WithLocation() throws Exception {
        UUID reciterId = UUID.randomUUID();
        when(createPlanUseCase.execute(any())).thenReturn(new PlanId(planUuid));

        String body = objectMapper.writeValueAsString(Map.of(
                "reciterId", reciterId,
                "direction", "FRONT_TO_BACK",
                "ayahsPerBlock", 5,
                "blocksPerSession", 3
        ));

        mockMvc.perform(post("/api/v1/memorization/plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/memorization/plans/" + planUuid))
                .andExpect(jsonPath("$.planId").value(planUuid.toString()));
    }

    @Test
    void createPlanReturns409WhenActivePlanExists() throws Exception {
        UUID reciterId = UUID.randomUUID();
        when(createPlanUseCase.execute(any()))
                .thenThrow(new ActivePlanExistsException(new StudentId(studentUuid)));

        String body = objectMapper.writeValueAsString(Map.of(
                "reciterId", reciterId,
                "direction", "FRONT_TO_BACK",
                "ayahsPerBlock", 5,
                "blocksPerSession", 3
        ));

        mockMvc.perform(post("/api/v1/memorization/plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ACTIVE_PLAN_EXISTS"));
    }

    @Test
    void listPlansReturnsArray() throws Exception {
        PlanSummaryResult summary = new PlanSummaryResult(
                planUuid, PlanStatus.IN_PROGRESS, Direction.FRONT_TO_BACK, 2, 15, LocalDateTime.now()
        );
        when(listStudentPlansUseCase.execute(any())).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/v1/memorization/plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].planId").value(planUuid.toString()))
                .andExpect(jsonPath("$[0].status").value("IN_PROGRESS"));
    }

    @Test
    void getActivePlanReturns200WhenExists() throws Exception {
        PlanSummaryResult summary = new PlanSummaryResult(
                planUuid, PlanStatus.IN_PROGRESS, Direction.FRONT_TO_BACK, 2, 15, LocalDateTime.now()
        );
        when(getActivePlanUseCase.execute(any())).thenReturn(Optional.of(summary));

        mockMvc.perform(get("/api/v1/memorization/plans/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planId").value(planUuid.toString()));
    }

    @Test
    void getActivePlanReturns204WhenNone() throws Exception {
        when(getActivePlanUseCase.execute(any())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/memorization/plans/active"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getProgressReturns200() throws Exception {
        PlanProgressResult progress = new PlanProgressResult(
                planUuid, PlanStatus.IN_PROGRESS, 120, 15, 3, 20, 6101, 1.93
        );
        when(getPlanProgressUseCase.execute(any(), eq(new PlanId(planUuid)))).thenReturn(progress);

        mockMvc.perform(get("/api/v1/memorization/plans/" + planUuid + "/progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMemorized").value(120))
                .andExpect(jsonPath("$.completionPct").value(1.93));
    }

    @Test
    void getProgressReturns404WhenPlanNotFound() throws Exception {
        when(getPlanProgressUseCase.execute(any(), any()))
                .thenThrow(new PlanNotFoundException(new PlanId(planUuid)));

        mockMvc.perform(get("/api/v1/memorization/plans/" + planUuid + "/progress"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PLAN_NOT_FOUND"));
    }

    @Test
    void resetPlanReturns204() throws Exception {
        doNothing().when(resetPlanUseCase).execute(any(), any());

        mockMvc.perform(post("/api/v1/memorization/plans/" + planUuid + "/reset"))
                .andExpect(status().isNoContent());
    }

    @Test
    void saveSurahReturns204() throws Exception {
        doNothing().when(saveSurahUseCase).execute(any(), any(), eq(2));

        mockMvc.perform(put("/api/v1/memorization/plans/" + planUuid + "/saved-surahs/2"))
                .andExpect(status().isNoContent());
    }

    @Test
    void saveSurahReturns409WhenRejected() throws Exception {
        doThrow(new SaveRejectedException(2)).when(saveSurahUseCase).execute(any(), any(), eq(2));

        mockMvc.perform(put("/api/v1/memorization/plans/" + planUuid + "/saved-surahs/2"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SAVE_REJECTED"));
    }

    @Test
    void unsaveSurahReturns204() throws Exception {
        doNothing().when(unsaveSurahUseCase).execute(any(), any(), eq(2));

        mockMvc.perform(delete("/api/v1/memorization/plans/" + planUuid + "/saved-surahs/2"))
                .andExpect(status().isNoContent());
    }

    @Test
    void nextSessionReturns200() throws Exception {
        UUID sessionUuid = UUID.randomUUID();
        SessionResult session = new SessionResult(sessionUuid, planUuid, SessionStatus.IN_PROGRESS, List.of());
        when(getNextSessionUseCase.execute(any(), eq(new PlanId(planUuid)))).thenReturn(session);

        mockMvc.perform(post("/api/v1/memorization/plans/" + planUuid + "/sessions/next"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(sessionUuid.toString()))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void nextSessionReturns404WhenPlanNotFound() throws Exception {
        when(getNextSessionUseCase.execute(any(), any()))
                .thenThrow(new PlanNotFoundException(new PlanId(planUuid)));

        mockMvc.perform(post("/api/v1/memorization/plans/" + planUuid + "/sessions/next"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PLAN_NOT_FOUND"));
    }

    @Test
    void getPlanDetailsReturns200() throws Exception {
        PlanDetailsResult details = new PlanDetailsResult(
                planUuid, PlanStatus.IN_PROGRESS, Direction.FRONT_TO_BACK,
                5, 3, 2, 15, 120, 15, LocalDateTime.now()
        );
        when(getPlanDetailsUseCase.execute(any(), eq(new PlanId(planUuid)))).thenReturn(details);

        mockMvc.perform(get("/api/v1/memorization/plans/" + planUuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planId").value(planUuid.toString()))
                .andExpect(jsonPath("$.ayahsPerBlock").value(5))
                .andExpect(jsonPath("$.blocksPerSession").value(3))
                .andExpect(jsonPath("$.totalMemorized").value(120));
    }

    @Test
    void getPlanDetailsReturns404WhenPlanNotFound() throws Exception {
        when(getPlanDetailsUseCase.execute(any(), any()))
                .thenThrow(new PlanNotFoundException(new PlanId(planUuid)));

        mockMvc.perform(get("/api/v1/memorization/plans/" + planUuid))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PLAN_NOT_FOUND"));
    }

    @Test
    void listSavedSurahsReturnsSortedArray() throws Exception {
        when(listSavedSurahsUseCase.execute(any(), eq(new PlanId(planUuid))))
                .thenReturn(List.of(2, 5, 9));

        mockMvc.perform(get("/api/v1/memorization/plans/" + planUuid + "/saved-surahs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value(2))
                .andExpect(jsonPath("$[2]").value(9));
    }

    @Test
    void getActiveSessionReturns200WhenPresent() throws Exception {
        UUID sessionUuid = UUID.randomUUID();
        SessionResult session = new SessionResult(sessionUuid, planUuid, SessionStatus.IN_PROGRESS, List.of());
        when(getActiveSessionUseCase.execute(any(), eq(new PlanId(planUuid))))
                .thenReturn(Optional.of(session));

        mockMvc.perform(get("/api/v1/memorization/plans/" + planUuid + "/sessions/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(sessionUuid.toString()));
    }

    @Test
    void getActiveSessionReturns204WhenNone() throws Exception {
        when(getActiveSessionUseCase.execute(any(), eq(new PlanId(planUuid))))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/memorization/plans/" + planUuid + "/sessions/active"))
                .andExpect(status().isNoContent());
    }
}
