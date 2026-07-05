package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.memorization.application.dto.MemorizationPredictionResult;
import com.quranhifd.backend.memorization.application.exception.AiPredictionUnavailableException;
import com.quranhifd.backend.memorization.application.port.in.query.GetStudentMemorizationPredictionUseCase;
import com.quranhifd.backend.memorization.infrastructure.in.web.exception.MemorizationExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StudentMemorizationPredictionControllerTest {

    private final GetStudentMemorizationPredictionUseCase predictionUseCase = mock(GetStudentMemorizationPredictionUseCase.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        StudentMemorizationPredictionController controller = new StudentMemorizationPredictionController(predictionUseCase);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new MemorizationExceptionHandler())
                .build();
    }

    @Test
    void predictReturns200WithRequiredJsonShape() throws Exception {
        UUID studentId = UUID.randomUUID();
        when(predictionUseCase.execute(any())).thenReturn(new MemorizationPredictionResult(
                18,
                LocalDate.of(2028, 1, 15),
                MemorizationPredictionResult.ConfidenceLevel.High,
                42.7,
                "The student has a stable pace.",
                List.of("Keep a fixed daily revision window.", "Review weak surahs weekly.")
        ));

        mockMvc.perform(get("/api/students/" + studentId + "/memorization-prediction"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimated_months_remaining").value(18))
                .andExpect(jsonPath("$.estimated_completion_date").value("2028-01-15"))
                .andExpect(jsonPath("$.confidence").value("High"))
                .andExpect(jsonPath("$.current_progress_percentage").value(42.7))
                .andExpect(jsonPath("$.analysis").value("The student has a stable pace."))
                .andExpect(jsonPath("$.recommendations[0]").value("Keep a fixed daily revision window."));
    }

    @Test
    void predictReturns503WhenAiServiceIsUnavailable() throws Exception {
        UUID studentId = UUID.randomUUID();
        when(predictionUseCase.execute(any())).thenThrow(new AiPredictionUnavailableException("AI unavailable"));

        mockMvc.perform(get("/api/students/" + studentId + "/memorization-prediction"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("AI_PREDICTION_UNAVAILABLE"));
    }
}
