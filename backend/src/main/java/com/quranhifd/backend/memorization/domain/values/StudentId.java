package com.quranhifd.backend.memorization.domain.values;

import java.util.UUID;

public record StudentId(UUID value) {
    public StudentId {
        if (value == null) {
            throw new IllegalArgumentException("value must not be null");
        }
    }
}
