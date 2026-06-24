package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.domain.values.Direction;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Request body to create a new memorization plan")
public record CreatePlanRequest(
        @Schema(description = "UUID of preferred reciter for audio streams", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID reciterId,

        @Schema(description = "Direction of memorization (e.g. FRONT_TO_BACK or BACK_TO_FRONT)", example = "FRONT_TO_BACK")
        Direction direction,

        @Schema(description = "Number of Ayahs to group in a single block", example = "5")
        int ayahsPerBlock,

        @Schema(description = "Number of blocks to study in a single session", example = "3")
        int blocksPerSession
) {
}
