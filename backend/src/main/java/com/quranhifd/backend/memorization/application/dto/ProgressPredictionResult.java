package com.quranhifd.backend.memorization.application.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record ProgressPredictionResult(
        UUID planId,
        LocalDateTime generatedAt,
        LocalDate estimatedCompletionDate,
        int estimatedDaysRemaining,
        Confidence confidence,
        Insight<PaceTrendLevel> paceTrend,
        Insight<RiskLevel> consistencyRisk,
        RecommendedDailyTarget recommendedDailyTarget,
        String summary,
        String disclaimer
) {
    public ProgressPredictionResult {
        Objects.requireNonNull(planId, "planId must not be null");
        Objects.requireNonNull(generatedAt, "generatedAt must not be null");
        Objects.requireNonNull(confidence, "confidence must not be null");
        Objects.requireNonNull(paceTrend, "paceTrend must not be null");
        Objects.requireNonNull(consistencyRisk, "consistencyRisk must not be null");
        Objects.requireNonNull(recommendedDailyTarget, "recommendedDailyTarget must not be null");
        Objects.requireNonNull(summary, "summary must not be null");
        Objects.requireNonNull(disclaimer, "disclaimer must not be null");
    }

    public enum Confidence {
        LOW,
        MEDIUM,
        HIGH
    }

    public enum PaceTrendLevel {
        SLOWING,
        STEADY,
        IMPROVING,
        UNKNOWN
    }

    public enum RiskLevel {
        LOW,
        MEDIUM,
        HIGH,
        UNKNOWN
    }

    public record Insight<T extends Enum<T>>(T level, String message) {
        public Insight {
            Objects.requireNonNull(level, "level must not be null");
            Objects.requireNonNull(message, "message must not be null");
        }
    }

    public record RecommendedDailyTarget(int ayahsPerDay, String message) {
        public RecommendedDailyTarget {
            Objects.requireNonNull(message, "message must not be null");
        }
    }
}
