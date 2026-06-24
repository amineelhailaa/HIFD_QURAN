package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.port.in.query.GetMemorizationDashboardUseCase;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.DashboardResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/memorization/dashboard")
@Tag(name = "Memorization Dashboard", description = "Endpoints for students to retrieve their study dashboard overview, including statistics, streaks, and next steps.")
@SecurityRequirement(name = "bearerAuth")
public class MemorizationDashboardController {

    private final GetMemorizationDashboardUseCase getMemorizationDashboardUseCase;
    private final CurrentUserProvider currentUserProvider;

    public MemorizationDashboardController(
            GetMemorizationDashboardUseCase getMemorizationDashboardUseCase,
            CurrentUserProvider currentUserProvider
    ) {
        this.getMemorizationDashboardUseCase = getMemorizationDashboardUseCase;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    @Operation(summary = "Get student dashboard overview", description = "Retrieves an aggregated dashboard view containing the active plan, active session status, current streak, and progress metrics.")
    @ApiResponse(responseCode = "200", description = "Dashboard data retrieved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public DashboardResponse getDashboard() {
        return DashboardResponse.from(
                getMemorizationDashboardUseCase.execute(currentUserProvider.currentUserId())
        );
    }
}