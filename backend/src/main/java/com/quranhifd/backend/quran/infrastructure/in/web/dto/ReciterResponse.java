package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.ReciterResult;

import java.util.UUID;

public record ReciterResponse(
        UUID id,
        String name,
        String displayName
) {
    public static ReciterResponse from(ReciterResult result) {
        return new ReciterResponse(
                result.id(),
                result.name(),
                result.displayName()
        );
    }
}
