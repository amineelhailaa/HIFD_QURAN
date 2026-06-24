package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

@Schema(description = "Standard structure for all API error responses")
public record ApiErrorResponse(
        @Schema(description = "Domain-specific error code representing the class of error", example = "ACTIVE_PLAN_ALREADY_EXISTS")
        String code,

        @Schema(description = "Human-readable description of the error", example = "The student already has an active memorization plan.")
        String message,

        @Schema(description = "Additional context or key-value details regarding the error")
        Map<String, Object> details
) {
    public static ApiErrorResponse of(String code, String message) {
        return new ApiErrorResponse(code, message, Map.of());
    }
}
