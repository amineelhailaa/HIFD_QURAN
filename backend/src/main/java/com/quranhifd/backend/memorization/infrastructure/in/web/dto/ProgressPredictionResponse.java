package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.ProgressPredictionResult;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Structured Quran memorization finish estimate and supporting insights")
public record ProgressPredictionResponse(
        UUID planId,
        LocalDateTime generatedAt,
        LocalDate estimatedCompletionDate,
        int estimatedDaysRemaining,
        ProgressPredictionResult.Confidence confidence,
        InsightResponse<ProgressPredictionResult.PaceTrendLevel> paceTrend,
        InsightResponse<ProgressPredictionResult.RiskLevel> consistencyRisk,
        RecommendedDailyTargetResponse recommendedDailyTarget,
        String summary,
        String disclaimer
) {
    public static ProgressPredictionResponse from(ProgressPredictionResult result) {
        return new ProgressPredictionResponse(
                result.planId(),
                result.generatedAt(),
                result.estimatedCompletionDate(),
                result.estimatedDaysRemaining(),
                result.confidence(),
                InsightResponse.from(result.paceTrend()),
                InsightResponse.from(result.consistencyRisk()),
                RecommendedDailyTargetResponse.from(result.recommendedDailyTarget()),
                result.summary(),
                result.disclaimer()
        );
    }

    public record InsightResponse<T extends Enum<T>>(T level, String message) {
        public static <T extends Enum<T>> InsightResponse<T> from(ProgressPredictionResult.Insight<T> insight) {
            return new InsightResponse<>(insight.level(), insight.message());
        }
    }

    public record RecommendedDailyTargetResponse(int ayahsPerDay, String message) {
        public static RecommendedDailyTargetResponse from(ProgressPredictionResult.RecommendedDailyTarget target) {
            return new RecommendedDailyTargetResponse(target.ayahsPerDay(), target.message());
        }
    }
}
