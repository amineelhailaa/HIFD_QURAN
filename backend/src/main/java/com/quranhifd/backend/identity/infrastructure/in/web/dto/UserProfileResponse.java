package com.quranhifd.backend.identity.infrastructure.in.web.dto;

import com.quranhifd.backend.identity.application.dto.UserProfileResult;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Detailed user profile preferences and information")
public record UserProfileResponse(
        @Schema(description = "Unique user ID (Keycloak sub UUID)", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID userId,

        @Schema(description = "Display name of the user", example = "Amine")
        String displayName,

        @Schema(description = "UUID of preferred Quran reciter (null if not set)", example = "123e4567-e89b-12d3-a456-426614174000", nullable = true)
        UUID preferredReciterId,

        @Schema(description = "Preferred language code", example = "ar")
        String language
) {
    public static UserProfileResponse from(UserProfileResult result) {
        return new UserProfileResponse(
                result.userId(),
                result.displayName(),
                result.preferredReciterId(),
                result.language()
        );
    }
}
