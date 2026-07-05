package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.memorization.application.port.in.query.GetStudentMemorizationPredictionUseCase;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.ApiErrorResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.MemorizationPredictionResponse;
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
@RequestMapping("/api/students/{studentId}/memorization-prediction")
@Tag(name = "AI Memorization Prediction", description = "AI-powered Quran memorization progress predictions.")
@SecurityRequirement(name = "bearerAuth")
public class StudentMemorizationPredictionController {

    private final GetStudentMemorizationPredictionUseCase predictionUseCase;

    public StudentMemorizationPredictionController(GetStudentMemorizationPredictionUseCase predictionUseCase) {
        this.predictionUseCase = predictionUseCase;
    }

    @GetMapping
    @Operation(summary = "Predict a student's Quran memorization completion timeline")
    @ApiResponse(responseCode = "200", description = "Prediction generated successfully.")
    @ApiResponse(responseCode = "404", description = "Student or active memorization plan not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "422", description = "Not enough data to generate a reliable prediction.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "AI prediction service unavailable.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public MemorizationPredictionResponse predict(
            @PathVariable
            @Parameter(description = "The UUID of the student", example = "123e4567-e89b-12d3-a456-426614174000")
            UUID studentId
    ) {
        return MemorizationPredictionResponse.from(predictionUseCase.execute(studentId));
    }
}
