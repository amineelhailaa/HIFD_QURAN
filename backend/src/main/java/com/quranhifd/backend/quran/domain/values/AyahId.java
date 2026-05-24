package com.quranhifd.backend.quran.domain.values;

import java.util.Objects;
import java.util.UUID;

public record AyahId(UUID ayahId) {
    public AyahId {
        Objects.requireNonNull(ayahId);
    }
}
