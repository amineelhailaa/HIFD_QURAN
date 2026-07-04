package com.quranhifd.backend.identity.infrastructure.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request body to sync user profile from identity provider")
public record SyncUserProfileRequest(
        @Schema(description = "User's display name to initialize in the local database", example = "Amine", requiredMode = Schema.RequiredMode.REQUIRED)
        String displayName
) {
}
