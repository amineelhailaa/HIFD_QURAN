package com.quranhifd.backend.identity.infrastructure.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

@Schema(description = "Standard structure for all API error responses")
public record ApiErrorResponse(
        @Schema(description = "Domain-specific error code representing the class of error", example = "USER_PROFILE_NOT_FOUND")
        String code,

        @Schema(description = "Human-readable description of the error", example = "The requested user profile was not found.")
        String message,

        @Schema(description = "Additional context or key-value details regarding the error")
        Map<String, Object> details
) {
    public static ApiErrorResponse of(String code, String message) {
        return new ApiErrorResponse(code, message, Map.of());
    }
}
