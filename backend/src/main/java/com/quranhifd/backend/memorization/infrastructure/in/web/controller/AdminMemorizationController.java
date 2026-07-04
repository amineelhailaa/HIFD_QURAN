package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.memorization.application.port.in.query.AdminGetStudentProgressUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.AdminGetStudentStreakUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.AdminListStudentPlansUseCase;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.PlanProgressResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.PlanSummaryResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.StreakResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/students/{studentId}/memorization")
@Tag(name = "Admin — Student Monitoring", description = "Endpoints for administrators to monitor student plans, streaks, and learning progress.")
@SecurityRequirement(name = "bearerAuth")
public class AdminMemorizationController {

    private final AdminListStudentPlansUseCase listPlansUseCase;
    private final AdminGetStudentStreakUseCase getStreakUseCase;
    private final AdminGetStudentProgressUseCase getProgressUseCase;

    public AdminMemorizationController(
            AdminListStudentPlansUseCase listPlansUseCase,
            AdminGetStudentStreakUseCase getStreakUseCase,
            AdminGetStudentProgressUseCase getProgressUseCase
    ) {
        this.listPlansUseCase = listPlansUseCase;
        this.getStreakUseCase = getStreakUseCase;
        this.getProgressUseCase = getProgressUseCase;
    }

    @GetMapping("/plans")
    @Operation(summary = "List a student's plans (Admin)", description = "Retrieves all memorization plans belonging to a specific student. Requires administrator privileges.")
    @ApiResponse(responseCode = "200", description = "Plans retrieved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Forbidden - Requires ADMIN role.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public List<PlanSummaryResponse> listPlans(
            @PathVariable @Parameter(description = "The UUID of the student to monitor", example = "123e4567-e89b-12d3-a456-426614174000") UUID studentId
    ) {
        return listPlansUseCase.execute(studentId)
                .stream()
                .map(PlanSummaryResponse::from)
                .toList();
    }

    @GetMapping("/streak")
    @Operation(summary = "Get a student's streak (Admin)", description = "Retrieves the daily study streak stats of a specific student. Requires administrator privileges.")
    @ApiResponse(responseCode = "200", description = "Streak details retrieved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Forbidden - Requires ADMIN role.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public StreakResponse getStreak(
            @PathVariable @Parameter(description = "The UUID of the student to monitor", example = "123e4567-e89b-12d3-a456-426614174000") UUID studentId
    ) {
        return StreakResponse.from(getStreakUseCase.execute(studentId));
    }

    @GetMapping("/progress")
    @Operation(summary = "Get a student's plan progress (Admin)", description = "Retrieves the detailed progress metrics of a specific plan for a student. Requires administrator privileges.")
    @ApiResponse(responseCode = "200", description = "Plan progress retrieved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Forbidden - Requires ADMIN role.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Plan not found for this student.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public PlanProgressResponse getProgress(
            @PathVariable @Parameter(description = "The UUID of the student to monitor", example = "123e4567-e89b-12d3-a456-426614174000") UUID studentId,
            @RequestParam @Parameter(description = "The UUID of the memorization plan", example = "987f6543-e89b-12d3-a456-426614174000") UUID planId
    ) {
        return PlanProgressResponse.from(getProgressUseCase.execute(studentId, planId));
    }
}