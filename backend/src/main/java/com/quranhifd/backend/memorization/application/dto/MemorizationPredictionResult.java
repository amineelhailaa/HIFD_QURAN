package com.quranhifd.backend.memorization.application.dto;

import java.time.LocalDate;
import java.util.List;

public record MemorizationPredictionResult(
        int estimatedMonthsRemaining,
        LocalDate estimatedCompletionDate,
        ConfidenceLevel confidence,
        double currentProgressPercentage,
        String analysis,
        List<String> recommendations
) {
    public MemorizationPredictionResult {
        if (estimatedMonthsRemaining < 0) {
            throw new IllegalArgumentException("estimatedMonthsRemaining must not be negative");
        }
        if (estimatedCompletionDate == null) {
            throw new IllegalArgumentException("estimatedCompletionDate must not be null");
        }
        if (confidence == null) {
            throw new IllegalArgumentException("confidence must not be null");
        }
        if (currentProgressPercentage < 0.0 || currentProgressPercentage > 100.0) {
            throw new IllegalArgumentException("currentProgressPercentage must be between 0 and 100");
        }
        if (analysis == null || analysis.isBlank()) {
            throw new IllegalArgumentException("analysis must not be blank");
        }
        recommendations = List.copyOf(recommendations == null ? List.of() : recommendations);
    }

    public enum ConfidenceLevel {
        High,
        Medium,
        Low
    }
}
