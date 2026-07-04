package com.quranhifd.backend.identity.domain.model;

import java.util.Objects;
import java.util.UUID;

public class UserProfile {
    private final UUID userId;
    private String displayName;
    private UUID preferredReciterId;
    private String language;

    public UserProfile(UUID userId, String displayName, UUID preferredReciterId, String language) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.displayName = Objects.requireNonNull(displayName, "displayName must not be null");
        this.preferredReciterId = preferredReciterId;
        this.language = language != null ? language : "en";
    }

    public UUID getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public UUID getPreferredReciterId() {
        return preferredReciterId;
    }

    public String getLanguage() {
        return language;
    }

    public void sync(String displayName) {
        this.displayName = displayName;
    }

    public void update(String displayName, UUID preferredReciterId, String language) {
        if (displayName != null) this.displayName = displayName;
        if (preferredReciterId != null) this.preferredReciterId = preferredReciterId;
        if (language != null) this.language = language;
    }
}
