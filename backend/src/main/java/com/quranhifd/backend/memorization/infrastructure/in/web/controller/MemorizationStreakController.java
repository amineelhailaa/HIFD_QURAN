package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.port.in.query.GetStreakHistoryUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetStudentStreakUseCase;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.StreakResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/memorization/streak")
@Tag(name = "Memorization Streak", description = "Endpoints for students to track their daily memorization streak activity and history.")
@SecurityRequirement(name = "bearerAuth")
public class MemorizationStreakController {

    private final GetStudentStreakUseCase getStudentStreakUseCase;
    private final GetStreakHistoryUseCase getStreakHistoryUseCase;
    private final CurrentUserProvider currentUserProvider;

    public MemorizationStreakController(
            GetStudentStreakUseCase getStudentStreakUseCase,
            GetStreakHistoryUseCase getStreakHistoryUseCase,
            CurrentUserProvider currentUserProvider
    ) {
        this.getStudentStreakUseCase = getStudentStreakUseCase;
        this.getStreakHistoryUseCase = getStreakHistoryUseCase;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    @Operation(summary = "Get current streak", description = "Retrieves the current student's active memorization streak details (count, best streak, etc.).")
    @ApiResponse(responseCode = "200", description = "Streak details retrieved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public StreakResponse getStreak() {
        return StreakResponse.from(getStudentStreakUseCase.execute(currentStudentId()));
    }

    @GetMapping("/history")
    @Operation(summary = "Get streak history dates", description = "Retrieves a list of dates on which the student completed study sessions, within an optional date range.")
    @ApiResponse(responseCode = "200", description = "Streak history dates retrieved successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid request parameters.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public List<LocalDate> getStreakHistory(
            @RequestParam(required = false) @Parameter(description = "Start date filter (YYYY-MM-DD)", example = "2026-06-01") LocalDate from,
            @RequestParam(required = false) @Parameter(description = "End date filter (YYYY-MM-DD)", example = "2026-06-24") LocalDate to
    ) {
        return getStreakHistoryUseCase.execute(currentStudentId(), from, to);
    }

    private UUID currentStudentId() {
        return currentUserProvider.currentUserId();
    }
}