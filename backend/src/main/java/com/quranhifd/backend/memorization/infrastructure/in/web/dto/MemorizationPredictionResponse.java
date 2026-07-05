package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.MemorizationPredictionResult;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "AI-powered prediction of a student's Quran memorization progress")
public record MemorizationPredictionResponse(
        @Schema(description = "Estimated months needed to complete memorizing the Quran", example = "18")
        int estimated_months_remaining,

        @Schema(description = "Estimated Quran memorization completion date", example = "2028-01-15")
        LocalDate estimated_completion_date,

        @Schema(description = "Prediction confidence: High, Medium, or Low", example = "High")
        String confidence,

        @Schema(description = "Current completion percentage", example = "42.7")
        double current_progress_percentage,

        @Schema(description = "Detailed explanation of the prediction")
        String analysis,

        @Schema(description = "Personalized recommendations for improving progress")
        List<String> recommendations
) {
    public static MemorizationPredictionResponse from(MemorizationPredictionResult result) {
        return new MemorizationPredictionResponse(
                result.estimatedMonthsRemaining(),
                result.estimatedCompletionDate(),
                result.confidence().name(),
                result.currentProgressPercentage(),
                result.analysis(),
                result.recommendations()
        );
    }
}
