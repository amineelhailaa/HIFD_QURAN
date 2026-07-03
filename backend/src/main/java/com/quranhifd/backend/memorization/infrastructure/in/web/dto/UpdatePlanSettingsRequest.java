package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Editable memorization plan settings")
public record UpdatePlanSettingsRequest(
        @Schema(description = "Selected reciter identifier", example = "987f6543-e89b-12d3-a456-426614174000")
        UUID reciterId,

        @Schema(description = "Configured number of Ayahs grouped per block", example = "5")
        int ayahsPerBlock,

        @Schema(description = "Configured number of blocks studied per session", example = "3")
        int blocksPerSession
) { }
