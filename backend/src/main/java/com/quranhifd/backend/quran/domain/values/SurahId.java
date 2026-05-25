package com.quranhifd.backend.quran.domain.values;

import java.util.Objects;
import java.util.UUID;

public record     SurahId(UUID surahId) {
    public SurahId {
        Objects.requireNonNull(surahId);
    }
}
