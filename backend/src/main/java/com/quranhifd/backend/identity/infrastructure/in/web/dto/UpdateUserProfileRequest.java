package com.quranhifd.backend.identity.infrastructure.in.web.dto;

import java.util.UUID;

public record UpdateUserProfileRequest(
        String displayName,
        UUID preferredReciterId,
        String language
) {
}
