package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Response containing the UUID of the newly created plan")
public record CreatePlanResponse(
        @Schema(description = "The UUID of the created memorization plan", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID planId
) {
}
