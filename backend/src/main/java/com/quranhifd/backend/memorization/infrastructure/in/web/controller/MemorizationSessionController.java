package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.dto.AdvanceBlockPhaseInput;
import com.quranhifd.backend.memorization.application.port.in.command.AbandonSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.AdvanceBlockPhaseUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.CompleteSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetSessionDetailsUseCase;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.AdvanceBlockPhaseRequest;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.BlockResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.SessionResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/memorization/sessions")
@Tag(name = "Memorization Sessions", description = "Endpoints for students to manage active study sessions and advance block learning phases.")
@SecurityRequirement(name = "bearerAuth")
public class MemorizationSessionController {

    private final AdvanceBlockPhaseUseCase advanceBlockPhaseUseCase;
    private final CompleteSessionUseCase completeSessionUseCase;
    private final AbandonSessionUseCase abandonSessionUseCase;
    private final GetSessionDetailsUseCase getSessionDetailsUseCase;
    private final CurrentUserProvider currentUserProvider;

    public MemorizationSessionController(
            AdvanceBlockPhaseUseCase advanceBlockPhaseUseCase,
            CompleteSessionUseCase completeSessionUseCase,
            AbandonSessionUseCase abandonSessionUseCase,
            GetSessionDetailsUseCase getSessionDetailsUseCase,
            CurrentUserProvider currentUserProvider
    ) {
        this.advanceBlockPhaseUseCase = advanceBlockPhaseUseCase;
        this.completeSessionUseCase = completeSessionUseCase;
        this.abandonSessionUseCase = abandonSessionUseCase;
        this.getSessionDetailsUseCase = getSessionDetailsUseCase;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/{sessionId}")
    @Operation(summary = "Get session details", description = "Retrieves details of a specific study session, including all its associated blocks, tasks, and state.")
    @ApiResponse(responseCode = "200", description = "Session details retrieved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Session not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public SessionResponse getSession(
            @PathVariable @Parameter(description = "The UUID of the study session", example = "123e4567-e89b-12d3-a456-426614174000") UUID sessionId
    ) {
        return SessionResponse.from(
                getSessionDetailsUseCase.execute(currentStudentId(), sessionId)
        );
    }

    @PatchMapping("/{sessionId}/blocks/{blockId}/phase")
    @Operation(summary = "Advance a block's phase", description = "Advances the study phase of a specific Ayah block within a session (e.g. from LEARN to PRACTICE, or PRACTICE to TEST).")
    @ApiResponse(responseCode = "200", description = "Block phase updated successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid request body or phase transition.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Session or block not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Conflict in session state or user ownership.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public BlockResponse advanceBlockPhase(
            @PathVariable @Parameter(description = "The UUID of the session", example = "123e4567-e89b-12d3-a456-426614174000") UUID sessionId,
            @PathVariable @Parameter(description = "The UUID of the block to update", example = "987f6543-e89b-12d3-a456-426614174000") UUID blockId,
            @RequestBody AdvanceBlockPhaseRequest request
    ) {
        return BlockResponse.from(advanceBlockPhaseUseCase.execute(
                new AdvanceBlockPhaseInput(
                        currentStudentId(),
                        sessionId,
                        blockId,
                        request.targetPhase()
                )
        ));
    }

    @PostMapping("/{sessionId}/complete")
    @Operation(summary = "Complete a session", description = "Marks an active study session as completed, saving student progress and updating streaks.")
    @ApiResponse(responseCode = "204", description = "Session completed successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Session not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Conflict - Session cannot be completed (e.g. not all blocks are tested).", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<Void> completeSession(
            @PathVariable @Parameter(description = "The UUID of the session to complete", example = "123e4567-e89b-12d3-a456-426614174000") UUID sessionId
    ) {
        completeSessionUseCase.execute(currentStudentId(), sessionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{sessionId}/abandon")
    @Operation(summary = "Abandon a session", description = "Abandons/discards the current study session without saving progress or updating streaks.")
    @ApiResponse(responseCode = "204", description = "Session abandoned successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Session not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<Void> abandonSession(
            @PathVariable @Parameter(description = "The UUID of the session to abandon", example = "123e4567-e89b-12d3-a456-426614174000") UUID sessionId
    ) {
        abandonSessionUseCase.execute(currentStudentId(), sessionId);
        return ResponseEntity.noContent().build();
    }

    private UUID currentStudentId() {
        return currentUserProvider.currentUserId();
    }
}