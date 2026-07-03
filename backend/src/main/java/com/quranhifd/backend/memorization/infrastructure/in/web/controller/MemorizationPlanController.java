package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.dto.CreatePlanInput;
import com.quranhifd.backend.memorization.application.dto.UpdatePlanSettingsInput;
import com.quranhifd.backend.memorization.application.port.in.command.*;
import com.quranhifd.backend.memorization.application.port.in.query.*;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/memorization/plans")
@Tag(name = "Memorization Plans", description = "Endpoints for students to create, configure, and monitor their Quran memorization plans.")
@SecurityRequirement(name = "bearerAuth")
public class MemorizationPlanController {

    private final CreatePlanUseCase createPlanUseCase;
    private final UpdatePlanSettingsUseCase updatePlanSettingsUseCase;
    private final ArchivePlanUseCase archivePlanUseCase;
    private final ListStudentPlansUseCase listStudentPlansUseCase;
    private final GetActivePlanUseCase getActivePlanUseCase;
    private final GetPlanProgressUseCase getPlanProgressUseCase;
    private final ResetPlanUseCase resetPlanUseCase;
    private final SaveSurahUseCase saveSurahUseCase;
    private final UnsaveSurahUseCase unsaveSurahUseCase;
    private final GetNextSessionUseCase getNextSessionUseCase;
    private final GetPlanDetailsUseCase getPlanDetailsUseCase;
    private final ListSavedSurahsUseCase listSavedSurahsUseCase;
    private final GetActiveSessionUseCase getActiveSessionUseCase;
    private final CurrentUserProvider currentUserProvider;

    public MemorizationPlanController(
            CreatePlanUseCase createPlanUseCase,
            UpdatePlanSettingsUseCase updatePlanSettingsUseCase,
            ArchivePlanUseCase archivePlanUseCase,
            ListStudentPlansUseCase listStudentPlansUseCase,
            GetActivePlanUseCase getActivePlanUseCase,
            GetPlanProgressUseCase getPlanProgressUseCase,
            ResetPlanUseCase resetPlanUseCase,
            SaveSurahUseCase saveSurahUseCase,
            UnsaveSurahUseCase unsaveSurahUseCase,
            GetNextSessionUseCase getNextSessionUseCase,
            GetPlanDetailsUseCase getPlanDetailsUseCase,
            ListSavedSurahsUseCase listSavedSurahsUseCase,
            GetActiveSessionUseCase getActiveSessionUseCase,
            CurrentUserProvider currentUserProvider
    ) {
        this.createPlanUseCase = createPlanUseCase;
        this.updatePlanSettingsUseCase = updatePlanSettingsUseCase;
        this.archivePlanUseCase = archivePlanUseCase;
        this.listStudentPlansUseCase = listStudentPlansUseCase;
        this.getActivePlanUseCase = getActivePlanUseCase;
        this.getPlanProgressUseCase = getPlanProgressUseCase;
        this.resetPlanUseCase = resetPlanUseCase;
        this.saveSurahUseCase = saveSurahUseCase;
        this.unsaveSurahUseCase = unsaveSurahUseCase;
        this.getNextSessionUseCase = getNextSessionUseCase;
        this.getPlanDetailsUseCase = getPlanDetailsUseCase;
        this.listSavedSurahsUseCase = listSavedSurahsUseCase;
        this.getActiveSessionUseCase = getActiveSessionUseCase;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping
    @Operation(summary = "Create a new memorization plan", description = "Initializes a new customized memorization plan for the current student. Only one active plan can exist at a time.")
    @ApiResponse(responseCode = "201", description = "Plan created successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid plan configuration.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid credentials.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Conflict - Student already has an active plan.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<CreatePlanResponse> createPlan(@RequestBody CreatePlanRequest request) {
        UUID studentId = currentUserProvider.currentUserId();
        CreatePlanInput input = new CreatePlanInput(
                studentId,
                request.reciterId(),
                request.direction(),
                request.ayahsPerBlock(),
                request.blocksPerSession()
        );
        UUID planId = createPlanUseCase.execute(input);
        return ResponseEntity
                .created(URI.create("/api/v1/memorization/plans/" + planId))
                .body(new CreatePlanResponse(planId));
    }

    @PatchMapping("/{planId}/settings")
    @Operation(summary = "Update plan settings", description = "Updates editable settings for an active memorization plan without changing direction or progress.")
    @ApiResponse(responseCode = "200", description = "Plan settings updated successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid plan configuration.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Plan or reciter not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Conflict - Plan settings cannot be updated in this state.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public PlanDetailsResponse updatePlanSettings(
            @PathVariable @Parameter(description = "The UUID of the memorization plan", example = "123e4567-e89b-12d3-a456-426614174000") UUID planId,
            @RequestBody UpdatePlanSettingsRequest request
    ) {
        UpdatePlanSettingsInput input = new UpdatePlanSettingsInput(
                currentStudentId(),
                planId,
                request.reciterId(),
                request.ayahsPerBlock(),
                request.blocksPerSession()
        );

        return PlanDetailsResponse.from(updatePlanSettingsUseCase.execute(input));
    }

    @GetMapping
    @Operation(summary = "List student's plans", description = "Retrieves all memorization plans (active, archived, completed) belonging to the current student.")
    @ApiResponse(responseCode = "200", description = "Plans retrieved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public List<PlanSummaryResponse> listPlans() {
        return listStudentPlansUseCase.execute(currentStudentId())
                .stream()
                .map(PlanSummaryResponse::from)
                .toList();
    }

    @GetMapping("/active")
    @Operation(summary = "Get the active plan", description = "Retrieves the summary of the current student's active plan, if one exists.")
    @ApiResponse(responseCode = "200", description = "Active plan retrieved successfully.")
    @ApiResponse(responseCode = "204", description = "No active plan found.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<PlanSummaryResponse> getActivePlan() {
        return getActivePlanUseCase.execute(currentStudentId())
                .map(PlanSummaryResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/{planId}")
    @Operation(summary = "Get plan details", description = "Retrieves comprehensive details of a specific plan by its UUID, including its blocks and settings.")
    @ApiResponse(responseCode = "200", description = "Plan details retrieved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Plan not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public PlanDetailsResponse getPlanDetails(
            @PathVariable @Parameter(description = "The UUID of the memorization plan", example = "123e4567-e89b-12d3-a456-426614174000") UUID planId
    ) {
        return PlanDetailsResponse.from(getPlanDetailsUseCase.execute(currentStudentId(), planId));
    }

    @GetMapping("/{planId}/progress")
    @Operation(summary = "Get plan progress", description = "Calculates and returns statistics on the student's progress for a specific plan.")
    @ApiResponse(responseCode = "200", description = "Plan progress retrieved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Plan not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public PlanProgressResponse getProgress(
            @PathVariable @Parameter(description = "The UUID of the memorization plan", example = "123e4567-e89b-12d3-a456-426614174000") UUID planId
    ) {
        return PlanProgressResponse.from(getPlanProgressUseCase.execute(currentStudentId(), planId));
    }

    @GetMapping("/{planId}/saved-surahs")
    @Operation(summary = "List saved surahs", description = "Retrieves a list of Surah ranks (IDs) that are marked as saved or bookmarked in the plan.")
    @ApiResponse(responseCode = "200", description = "List of saved Surah ranks.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Plan not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public List<Integer> listSavedSurahs(
            @PathVariable @Parameter(description = "The UUID of the memorization plan", example = "123e4567-e89b-12d3-a456-426614174000") UUID planId
    ) {
        return listSavedSurahsUseCase.execute(currentStudentId(), planId);
    }

    @GetMapping("/{planId}/sessions/active")
    @Operation(summary = "Get active session", description = "Retrieves the currently running/active study session for this plan, if one exists.")
    @ApiResponse(responseCode = "200", description = "Active session details.")
    @ApiResponse(responseCode = "204", description = "No active session found.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Plan not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<SessionResponse> getActiveSession(
            @PathVariable @Parameter(description = "The UUID of the memorization plan", example = "123e4567-e89b-12d3-a456-426614174000") UUID planId
    ) {
        return getActiveSessionUseCase.execute(currentStudentId(), planId)
                .map(SessionResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/{planId}/reset")
    @Operation(summary = "Reset a plan", description = "Resets the progress of an active plan, setting all blocks back to the LEARN phase.")
    @ApiResponse(responseCode = "204", description = "Plan reset successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Plan not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Conflict - Action cannot be performed on this plan state.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<Void> resetPlan(
            @PathVariable @Parameter(description = "The UUID of the memorization plan to reset", example = "123e4567-e89b-12d3-a456-426614174000") UUID planId
    ) {
        resetPlanUseCase.execute(currentStudentId(), planId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{planId}/archive")
    @Operation(summary = "Archive a plan", description = "Archives the plan, disabling further study sessions but preserving history.")
    @ApiResponse(responseCode = "204", description = "Plan archived successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Plan not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<Void> archivePlan(
            @PathVariable @Parameter(description = "The UUID of the memorization plan to archive", example = "123e4567-e89b-12d3-a456-426614174000") UUID planId
    ) {
        archivePlanUseCase.execute(currentStudentId(), planId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{planId}/saved-surahs/{surahRank}")
    @Operation(summary = "Save a surah", description = "Marks a specific Surah as bookmarked/saved inside the context of this plan.")
    @ApiResponse(responseCode = "204", description = "Surah saved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Plan or Surah not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Conflict - Surah is already saved.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<Void> saveSurah(
            @PathVariable @Parameter(description = "The UUID of the memorization plan", example = "123e4567-e89b-12d3-a456-426614174000") UUID planId,
            @PathVariable @Parameter(description = "The rank of the Surah (1 to 114)", example = "1") int surahRank
    ) {
        saveSurahUseCase.execute(currentStudentId(), planId, surahRank);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{planId}/saved-surahs/{surahRank}")
    @Operation(summary = "Unsave a surah", description = "Removes a Surah from the bookmarked/saved list of this plan.")
    @ApiResponse(responseCode = "204", description = "Surah unsaved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Plan or Surah not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Conflict - Surah was not saved.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<Void> unsaveSurah(
            @PathVariable @Parameter(description = "The UUID of the memorization plan", example = "123e4567-e89b-12d3-a456-426614174000") UUID planId,
            @PathVariable @Parameter(description = "The rank of the Surah (1 to 114)", example = "1") int surahRank
    ) {
        unsaveSurahUseCase.execute(currentStudentId(), planId, surahRank);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{planId}/sessions/next")
    @Operation(summary = "Start next session", description = "Closes any active session and initiates the next study session for the plan, generating new blocks of Ayahs to practice.")
    @ApiResponse(responseCode = "200", description = "New session created successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Plan not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public SessionResponse nextSession(
            @PathVariable @Parameter(description = "The UUID of the memorization plan", example = "123e4567-e89b-12d3-a456-426614174000") UUID planId
    ) {
        return SessionResponse.from(
                getNextSessionUseCase.execute(currentStudentId(), planId)
        );
    }

    private UUID currentStudentId() {
        return currentUserProvider.currentUserId();
    }
}
