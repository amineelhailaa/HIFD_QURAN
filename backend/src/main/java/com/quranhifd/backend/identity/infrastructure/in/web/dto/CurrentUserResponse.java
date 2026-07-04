package com.quranhifd.backend.identity.infrastructure.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Set;
import java.util.UUID;

@Schema(description = "Information about the currently authenticated user")
public record CurrentUserResponse(
        @Schema(description = "Unique user ID (Keycloak sub UUID)", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID userId,

        @Schema(description = "Roles assigned to the user from Keycloak", example = "[\"ROLE_STUDENT\"]")
        Set<String> roles
) {
}
