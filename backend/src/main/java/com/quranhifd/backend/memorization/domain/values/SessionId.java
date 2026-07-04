package com.quranhifd.backend.memorization.domain.values;

import java.util.UUID;

public record SessionId(UUID id) {
    public SessionId {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
    }
}
