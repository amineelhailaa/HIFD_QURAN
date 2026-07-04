package com.quranhifd.backend.memorization.domain.values;

import java.util.UUID;

public record ReciterId(UUID value) {
    public ReciterId {
        if (value == null) {
            throw new IllegalArgumentException("value must not be null");
        }
    }
}
