package com.quranhifd.backend.identity.domain.exception;

import java.util.UUID;

public class UserProfileNotFoundException extends RuntimeException {
    private final UUID userId;

    public UserProfileNotFoundException(UUID userId) {
        super("User profile not found for ID: " + userId);
        this.userId = userId;
    }

    public UUID getUserId() {
        return userId;
    }
}
