package com.quranhifd.backend.quran.application.dto;

import java.util.UUID;

public record ReciterResult(
        UUID id,
        String name,
        String displayName
) {
}
