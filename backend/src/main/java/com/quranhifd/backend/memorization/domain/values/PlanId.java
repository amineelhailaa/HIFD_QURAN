package com.quranhifd.backend.memorization.domain.values;

import java.util.UUID;

public record PlanId(UUID id) {
    public PlanId {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
    }
}
