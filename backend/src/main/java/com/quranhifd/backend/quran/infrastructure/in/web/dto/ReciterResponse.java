package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.ReciterResult;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Representation of a Quran reciter")
public record ReciterResponse(
        @Schema(description = "Unique identifier of the reciter", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID id,

        @Schema(description = "Technical identifier name of the reciter", example = "ar.alafasy")
        String name,

        @Schema(description = "Human-readable display name of the reciter", example = "Mishary Rashid Alafasy")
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
