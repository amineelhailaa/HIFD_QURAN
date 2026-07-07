package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.dto.ProgressPredictionResult;
import com.quranhifd.backend.memorization.application.exception.InsufficientPredictionDataException;
import com.quranhifd.backend.memorization.application.exception.PredictionUnavailableException;
import com.quranhifd.backend.memorization.application.port.in.query.GetProgressPredictionUseCase;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.infrastructure.in.web.exception.MemorizationExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MemorizationPredictionControllerTest {

    private final GetProgressPredictionUseCase useCase = mock(GetProgressPredictionUseCase.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);
    private final UUID studentId = UUID.randomUUID();
    private final UUID planId = UUID.randomUUID();

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        when(currentUserProvider.currentUserId()).thenReturn(studentId);
        MemorizationPredictionController controller = new MemorizationPredictionController(useCase, currentUserProvider);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new MemorizationExceptionHandler())
                .build();
    }

    @Test
    void getPredictionReturnsTypedJson() throws Exception {
        when(useCase.execute(eq(studentId), eq(planId))).thenReturn(result());

        mockMvc.perform(get("/api/v1/memorization/plans/" + planId + "/prediction"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planId").value(planId.toString()))
                .andExpect(jsonPath("$.generatedAt").value("2026-07-07T12:00:00"))
                .andExpect(jsonPath("$.estimatedCompletionDate").value("2026-12-14"))
                .andExpect(jsonPath("$.estimatedDaysRemaining").value(160))
                .andExpect(jsonPath("$.confidence").value("MEDIUM"))
                .andExpect(jsonPath("$.paceTrend.level").value("STEADY"))
                .andExpect(jsonPath("$.consistencyRisk.level").value("LOW"))
                .andExpect(jsonPath("$.recommendedDailyTarget.ayahsPerDay").value(12))
                .andExpect(jsonPath("$.summary").value("Estimate based on recent sessions."))
                .andExpect(jsonPath("$.disclaimer").value("This prediction is an estimate, not a guarantee."));
    }

    @Test
    void predictionUnavailableMapsTo503() throws Exception {
        when(useCase.execute(eq(studentId), eq(planId)))
                .thenThrow(new PredictionUnavailableException("Prediction provider is unavailable."));

        mockMvc.perform(get("/api/v1/memorization/plans/" + planId + "/prediction"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("PREDICTION_UNAVAILABLE"));
    }

    @Test
    void insufficientDataMapsTo422() throws Exception {
        when(useCase.execute(eq(studentId), eq(planId)))
                .thenThrow(new InsufficientPredictionDataException(new PlanId(planId)));

        mockMvc.perform(get("/api/v1/memorization/plans/" + planId + "/prediction"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_PREDICTION_DATA"));
    }

    private ProgressPredictionResult result() {
        return new ProgressPredictionResult(
                planId,
                LocalDateTime.of(2026, 7, 7, 12, 0),
                LocalDate.of(2026, 12, 14),
                160,
                ProgressPredictionResult.Confidence.MEDIUM,
                new ProgressPredictionResult.Insight<>(ProgressPredictionResult.PaceTrendLevel.STEADY, "Steady pace."),
                new ProgressPredictionResult.Insight<>(ProgressPredictionResult.RiskLevel.LOW, "Low risk."),
                new ProgressPredictionResult.RecommendedDailyTarget(12, "Keep a realistic daily target."),
                "Estimate based on recent sessions.",
                "This prediction is an estimate, not a guarantee."
        );
    }
}
