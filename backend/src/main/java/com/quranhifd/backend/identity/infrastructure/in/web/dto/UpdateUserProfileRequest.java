package com.quranhifd.backend.identity.infrastructure.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Request body to update user profile preferences")
public record UpdateUserProfileRequest(
        @Schema(description = "Updated display name of the user", example = "Amine Dev", nullable = true)
        String displayName,

        @Schema(description = "UUID of preferred Quran reciter", example = "123e4567-e89b-12d3-a456-426614174000", nullable = true)
        UUID preferredReciterId,

        @Schema(description = "Preferred application language code", example = "ar", nullable = true)
        String language
) {
}
