package com.quranhifd.backend.memorization.infrastructure.out.prediction.langchain4j;

import com.quranhifd.backend.memorization.application.dto.ProgressPredictionInput;
import com.quranhifd.backend.memorization.application.dto.ProgressPredictionResult;
import com.quranhifd.backend.memorization.application.exception.PredictionUnavailableException;
import com.quranhifd.backend.memorization.application.port.out.ProgressPredictionPort;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class LangChainProgressPredictionAdapter implements ProgressPredictionPort {

    private final PredictionModelFactory modelFactory;
    private final ProgressPredictionPromptTemplate promptTemplate;
    private final ObjectMapper objectMapper;

    public LangChainProgressPredictionAdapter(PredictionModelFactory modelFactory,
                                              ProgressPredictionPromptTemplate promptTemplate,
                                              ObjectMapper objectMapper) {
        this.modelFactory = modelFactory;
        this.promptTemplate = promptTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public ProgressPredictionResult predict(ProgressPredictionInput input) {
        String prompt = promptTemplate.render(input);

        try {
            String rawResponse = modelFactory.createModel().chat(prompt);
            PredictionPayload payload = objectMapper.readValue(extractJson(rawResponse), PredictionPayload.class);
            return toResult(input, payload);
        } catch (PredictionUnavailableException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new PredictionUnavailableException("Prediction provider returned an unusable response.", ex);
        }
    }

    private ProgressPredictionResult toResult(ProgressPredictionInput input, PredictionPayload payload) {
        validate(payload, input.plan().status());

        LocalDate estimatedDate = null;
        if (payload.estimatedCompletionDate() != null && !payload.estimatedCompletionDate().isBlank()) {
            estimatedDate = LocalDate.parse(payload.estimatedCompletionDate());
        }

        return new ProgressPredictionResult(
                input.plan().planId(),
                LocalDateTime.now(),
                estimatedDate,
                payload.estimatedDaysRemaining(),
                payload.confidence(),
                new ProgressPredictionResult.Insight<>(
                        payload.paceTrend().level(),
                        payload.paceTrend().message()
                ),
                new ProgressPredictionResult.Insight<>(
                        payload.consistencyRisk().level(),
                        payload.consistencyRisk().message()
                ),
                payload.recommendedDailyTarget(),
                payload.summary(),
                payload.disclaimer()
        );
    }

    private void validate(PredictionPayload payload, PlanStatus planStatus) {
        if (payload == null) {
            throw new PredictionUnavailableException("Prediction response was empty.");
        }
        if (payload.estimatedDaysRemaining() == null || payload.estimatedDaysRemaining() < 0) {
            throw new PredictionUnavailableException("Prediction response included invalid days remaining.");
        }
        if (planStatus != PlanStatus.COMPLETED
                && (payload.estimatedCompletionDate() == null || payload.estimatedCompletionDate().isBlank())) {
            throw new PredictionUnavailableException("Prediction response did not include an estimated completion date.");
        }
        if (payload.confidence() == null || payload.paceTrend() == null || payload.consistencyRisk() == null) {
            throw new PredictionUnavailableException("Prediction response was missing required insight fields.");
        }
        if (payload.paceTrend().level() == null || isBlank(payload.paceTrend().message())) {
            throw new PredictionUnavailableException("Prediction response included an invalid pace trend.");
        }
        if (payload.consistencyRisk().level() == null || isBlank(payload.consistencyRisk().message())) {
            throw new PredictionUnavailableException("Prediction response included an invalid consistency risk.");
        }
        if (payload.recommendedDailyTarget() == null || payload.recommendedDailyTarget().ayahsPerDay() < 1
                || isBlank(payload.recommendedDailyTarget().message())) {
            throw new PredictionUnavailableException("Prediction response included an invalid daily target.");
        }
        if (isBlank(payload.summary()) || isBlank(payload.disclaimer())) {
            throw new PredictionUnavailableException("Prediction response was missing summary or disclaimer.");
        }
    }

    private String extractJson(String rawResponse) {
        if (rawResponse == null || rawResponse.isBlank()) {
            throw new PredictionUnavailableException("Prediction provider returned an empty response.");
        }

        String trimmed = rawResponse.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            int closingFence = trimmed.lastIndexOf("```");
            if (firstNewline >= 0 && closingFence > firstNewline) {
                trimmed = trimmed.substring(firstNewline + 1, closingFence).trim();
            }
        }

        int objectStart = trimmed.indexOf('{');
        int objectEnd = trimmed.lastIndexOf('}');
        if (objectStart < 0 || objectEnd < objectStart) {
            throw new PredictionUnavailableException("Prediction provider did not return a JSON object.");
        }
        return trimmed.substring(objectStart, objectEnd + 1);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private record PredictionPayload(
            String estimatedCompletionDate,
            Integer estimatedDaysRemaining,
            ProgressPredictionResult.Confidence confidence,
            PaceTrendPayload paceTrend,
            RiskPayload consistencyRisk,
            ProgressPredictionResult.RecommendedDailyTarget recommendedDailyTarget,
            String summary,
            String disclaimer
    ) { }

    private record PaceTrendPayload(
            ProgressPredictionResult.PaceTrendLevel level,
            String message
    ) { }

    private record RiskPayload(
            ProgressPredictionResult.RiskLevel level,
            String message
    ) { }
}
