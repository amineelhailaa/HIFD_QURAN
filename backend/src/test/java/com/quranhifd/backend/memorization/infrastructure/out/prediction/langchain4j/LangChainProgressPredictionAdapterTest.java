package com.quranhifd.backend.memorization.infrastructure.out.prediction.langchain4j;

import com.quranhifd.backend.memorization.application.dto.ProgressPredictionInput;
import com.quranhifd.backend.memorization.application.dto.ProgressPredictionResult;
import com.quranhifd.backend.memorization.application.exception.PredictionUnavailableException;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;
import dev.langchain4j.model.chat.ChatModel;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LangChainProgressPredictionAdapterTest {

    private final PredictionModelFactory modelFactory = mock(PredictionModelFactory.class);
    private final ChatModel chatModel = mock(ChatModel.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ProgressPredictionPromptTemplate promptTemplate = new ProgressPredictionPromptTemplate(objectMapper);
    private final LangChainProgressPredictionAdapter adapter =
            new LangChainProgressPredictionAdapter(modelFactory, promptTemplate, objectMapper);

    @Test
    void parsesValidJsonIntoProgressPredictionResult() {
        when(modelFactory.createModel()).thenReturn(chatModel);
        when(chatModel.chat(anyString())).thenReturn("""
                {
                  "estimatedCompletionDate": "2026-12-14",
                  "estimatedDaysRemaining": 160,
                  "confidence": "MEDIUM",
                  "paceTrend": {"level": "STEADY", "message": "Your pace is steady."},
                  "consistencyRisk": {"level": "LOW", "message": "Recent consistency is strong."},
                  "recommendedDailyTarget": {"ayahsPerDay": 12, "message": "Keep a gentle target."},
                  "summary": "Estimate based on recent sessions.",
                  "disclaimer": "This prediction is an estimate, not a guarantee."
                }
                """);

        ProgressPredictionResult result = adapter.predict(input(PlanStatus.IN_PROGRESS));

        assertEquals(LocalDate.of(2026, 12, 14), result.estimatedCompletionDate());
        assertEquals(160, result.estimatedDaysRemaining());
        assertEquals(ProgressPredictionResult.Confidence.MEDIUM, result.confidence());
        assertEquals(ProgressPredictionResult.PaceTrendLevel.STEADY, result.paceTrend().level());
        assertEquals(ProgressPredictionResult.RiskLevel.LOW, result.consistencyRisk().level());
        assertEquals(12, result.recommendedDailyTarget().ayahsPerDay());

        ArgumentCaptor<String> promptCaptor = ArgumentCaptor.forClass(String.class);
        verify(chatModel).chat(promptCaptor.capture());
        String prompt = promptCaptor.getValue();
        assertTrue(prompt.contains("Treat `pace` as the source of truth"));
        assertTrue(prompt.contains("\"pace\""));
        assertTrue(prompt.contains("\"expectedAyahsByNow\":370"));
        assertTrue(prompt.contains("\"missedPlanDays\":32"));
    }

    @Test
    void invalidJsonThrowsPredictionUnavailable() {
        when(modelFactory.createModel()).thenReturn(chatModel);
        when(chatModel.chat(anyString())).thenReturn("not json");

        assertThrows(PredictionUnavailableException.class, () -> adapter.predict(input(PlanStatus.IN_PROGRESS)));
    }

    @Test
    void invalidEnumThrowsPredictionUnavailable() {
        when(modelFactory.createModel()).thenReturn(chatModel);
        when(chatModel.chat(anyString())).thenReturn(validJson().replace("\"MEDIUM\"", "\"CERTAIN\""));

        assertThrows(PredictionUnavailableException.class, () -> adapter.predict(input(PlanStatus.IN_PROGRESS)));
    }

    @Test
    void negativeDaysThrowsPredictionUnavailable() {
        when(modelFactory.createModel()).thenReturn(chatModel);
        when(chatModel.chat(anyString())).thenReturn(validJson().replace("\"estimatedDaysRemaining\": 160", "\"estimatedDaysRemaining\": -1"));

        assertThrows(PredictionUnavailableException.class, () -> adapter.predict(input(PlanStatus.IN_PROGRESS)));
    }

    @Test
    void missingDisclaimerThrowsPredictionUnavailable() {
        when(modelFactory.createModel()).thenReturn(chatModel);
        when(chatModel.chat(anyString())).thenReturn(validJson().replace(
                "\"disclaimer\": \"This prediction is an estimate, not a guarantee.\"",
                "\"disclaimer\": \"\""
        ));

        assertThrows(PredictionUnavailableException.class, () -> adapter.predict(input(PlanStatus.IN_PROGRESS)));
    }

    private String validJson() {
        return """
                {
                  "estimatedCompletionDate": "2026-12-14",
                  "estimatedDaysRemaining": 160,
                  "confidence": "MEDIUM",
                  "paceTrend": {"level": "STEADY", "message": "Your pace is steady."},
                  "consistencyRisk": {"level": "LOW", "message": "Recent consistency is strong."},
                  "recommendedDailyTarget": {"ayahsPerDay": 12, "message": "Keep a gentle target."},
                  "summary": "Estimate based on recent sessions.",
                  "disclaimer": "This prediction is an estimate, not a guarantee."
                }
                """;
    }

    private ProgressPredictionInput input(PlanStatus status) {
        UUID planId = UUID.randomUUID();
        return new ProgressPredictionInput(
                new ProgressPredictionInput.PlanSnapshot(
                        planId,
                        status,
                        Direction.FRONT_TO_BACK,
                        5,
                        2,
                        new ProgressPredictionInput.AyahReference(2, 1),
                        3L,
                        LocalDateTime.of(2026, 6, 1, 9, 0)
                ),
                new ProgressPredictionInput.ProgressSnapshot(6236, 100, 0, 6136, 1.6, 10),
                new ProgressPredictionInput.PaceSnapshot(
                        LocalDate.of(2026, 6, 1),
                        LocalDate.of(2026, 7, 7),
                        37,
                        5,
                        32,
                        10,
                        370,
                        100,
                        -270,
                        10.0,
                        2.7,
                        614
                ),
                new ProgressPredictionInput.StreakSnapshot(4, 10, LocalDate.of(2026, 7, 1), 5),
                List.of(new ProgressPredictionInput.CompletedSessionSnapshot(
                        LocalDate.of(2026, 7, 1),
                        10,
                        new ProgressPredictionInput.AyahReference(1, 1),
                        new ProgressPredictionInput.AyahReference(1, 10)
                )),
                List.of(LocalDate.of(2026, 7, 1))
        );
    }
}
