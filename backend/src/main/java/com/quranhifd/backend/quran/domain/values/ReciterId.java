package com.quranhifd.backend.quran.domain.values;

import java.util.Objects;
import java.util.UUID;

public record ReciterId(UUID reciterId) {
    public ReciterId {
        Objects.requireNonNull(reciterId,"Reciter Id value must not be null");
    }
}
