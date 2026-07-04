package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.domain.values.BlockPhase;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request body to advance the learning phase of a block")
public record AdvanceBlockPhaseRequest(
        @Schema(description = "Target block phase to advance to", example = "PRACTICE")
        BlockPhase targetPhase
) {
}
