package com.quranhifd.backend.identity.infrastructure.in.web.dto;

import com.quranhifd.backend.identity.application.dto.UserProfileResult;

import java.util.UUID;

public record UserProfileResponse(
        UUID userId,
        String displayName,
        UUID preferredReciterId,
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
