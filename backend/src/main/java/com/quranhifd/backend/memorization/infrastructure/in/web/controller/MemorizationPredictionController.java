package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.port.in.query.GetProgressPredictionUseCase;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.ApiErrorResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.ProgressPredictionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/memorization/plans/{planId}/prediction")
@Tag(name = "Memorization Predictions", description = "Endpoints for AI-assisted memorization progress estimates.")
@SecurityRequirement(name = "bearerAuth")
public class MemorizationPredictionController {

    private final GetProgressPredictionUseCase getProgressPredictionUseCase;
    private final CurrentUserProvider currentUserProvider;

    public MemorizationPredictionController(GetProgressPredictionUseCase getProgressPredictionUseCase,
                                            CurrentUserProvider currentUserProvider) {
        this.getProgressPredictionUseCase = getProgressPredictionUseCase;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    @Operation(summary = "Predict Quran completion estimate", description = "Generates an estimate for when the current student may finish the Quran at their recent memorization pace.")
    @ApiResponse(responseCode = "200", description = "Prediction generated successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Plan not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "422", description = "Not enough memorization history to generate a prediction.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "Prediction provider unavailable.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ProgressPredictionResponse getPrediction(
            @PathVariable @Parameter(description = "The UUID of the memorization plan", example = "123e4567-e89b-12d3-a456-426614174000") UUID planId
    ) {
        return ProgressPredictionResponse.from(
                getProgressPredictionUseCase.execute(currentUserProvider.currentUserId(), planId)
        );
    }
}
