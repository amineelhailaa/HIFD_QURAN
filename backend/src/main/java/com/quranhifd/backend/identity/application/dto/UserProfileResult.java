package com.quranhifd.backend.identity.application.dto;

import java.util.UUID;

public record UserProfileResult(
        UUID userId,
        String displayName,
        UUID preferredReciterId,
        String language
) {
}
