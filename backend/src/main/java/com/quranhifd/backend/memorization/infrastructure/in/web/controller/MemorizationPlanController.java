package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.dto.CreatePlanInput;
import com.quranhifd.backend.memorization.application.port.in.command.*;
import com.quranhifd.backend.memorization.application.port.in.query.*;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/memorization/plans")
public class MemorizationPlanController {

    private final CreatePlanUseCase createPlanUseCase;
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

    @GetMapping
    public List<PlanSummaryResponse> listPlans() {
        return listStudentPlansUseCase.execute(currentStudentId())
                .stream()
                .map(PlanSummaryResponse::from)
                .toList();
    }

    @GetMapping("/active")
    public ResponseEntity<PlanSummaryResponse> getActivePlan() {
        return getActivePlanUseCase.execute(currentStudentId())
                .map(PlanSummaryResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/{planId}")
    public PlanDetailsResponse getPlanDetails(@PathVariable UUID planId) {
        return PlanDetailsResponse.from(getPlanDetailsUseCase.execute(currentStudentId(), planId));
    }

    @GetMapping("/{planId}/progress")
    public PlanProgressResponse getProgress(@PathVariable UUID planId) {
        return PlanProgressResponse.from(getPlanProgressUseCase.execute(currentStudentId(), planId));
    }

    @GetMapping("/{planId}/saved-surahs")
    public List<Integer> listSavedSurahs(@PathVariable UUID planId) {
        return listSavedSurahsUseCase.execute(currentStudentId(), planId);
    }

    @GetMapping("/{planId}/sessions/active")
    public ResponseEntity<SessionResponse> getActiveSession(@PathVariable UUID planId) {
        return getActiveSessionUseCase.execute(currentStudentId(), planId)
                .map(SessionResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/{planId}/reset")
    public ResponseEntity<Void> resetPlan(@PathVariable UUID planId) {
        resetPlanUseCase.execute(currentStudentId(), planId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{planId}/archive")
    public ResponseEntity<Void> archivePlan(@PathVariable UUID planId) {
        archivePlanUseCase.execute(currentStudentId(), planId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{planId}/saved-surahs/{surahRank}")
    public ResponseEntity<Void> saveSurah(@PathVariable UUID planId, @PathVariable int surahRank) {
        saveSurahUseCase.execute(currentStudentId(), planId, surahRank);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{planId}/saved-surahs/{surahRank}")
    public ResponseEntity<Void> unsaveSurah(@PathVariable UUID planId, @PathVariable int surahRank) {
        unsaveSurahUseCase.execute(currentStudentId(), planId, surahRank);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{planId}/sessions/next")
    public SessionResponse nextSession(@PathVariable UUID planId) {
        return SessionResponse.from(
                getNextSessionUseCase.execute(currentStudentId(), planId)
        );
    }

    private UUID currentStudentId() {
        return currentUserProvider.currentUserId();
    }
}