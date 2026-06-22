package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.in.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.dto.CreatePlanInput;
import com.quranhifd.backend.memorization.application.dto.PlanDetailsResult;
import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.application.port.in.command.ArchivePlanUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.CreatePlanUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.ResetPlanUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.SaveSurahUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.UnsaveSurahUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetActivePlanUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetActiveSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetNextSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetPlanDetailsUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetPlanProgressUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.ListSavedSurahsUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.ListStudentPlansUseCase;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.CreatePlanRequest;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.CreatePlanResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.SessionResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        PlanId planId = createPlanUseCase.execute(input);
        return ResponseEntity
                .created(URI.create("/api/v1/memorization/plans/" + planId.id()))
                .body(new CreatePlanResponse(planId.id()));
    }

    @GetMapping
    public List<PlanSummaryResult> listPlans() {
        return listStudentPlansUseCase.execute(currentStudentId());
    }

    @GetMapping("/active")
    public ResponseEntity<PlanSummaryResult> getActivePlan() {
        return getActivePlanUseCase.execute(currentStudentId())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/{planId}")
    public PlanDetailsResult getPlanDetails(@PathVariable UUID planId) {
        return getPlanDetailsUseCase.execute(currentStudentId(), new PlanId(planId));
    }

    @GetMapping("/{planId}/progress")
    public PlanProgressResult getProgress(@PathVariable UUID planId) {
        return getPlanProgressUseCase.execute(currentStudentId(), new PlanId(planId));
    }

    @GetMapping("/{planId}/saved-surahs")
    public List<Integer> listSavedSurahs(@PathVariable UUID planId) {
        return listSavedSurahsUseCase.execute(currentStudentId(), new PlanId(planId));
    }

    @GetMapping("/{planId}/sessions/active")
    public ResponseEntity<SessionResponse> getActiveSession(@PathVariable UUID planId) {
        return getActiveSessionUseCase.execute(currentStudentId(), new PlanId(planId))
                .map(SessionResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/{planId}/reset")
    public ResponseEntity<Void> resetPlan(@PathVariable UUID planId) {
        resetPlanUseCase.execute(currentStudentId(), new PlanId(planId));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{planId}/archive")
    public ResponseEntity<Void> archivePlan(@PathVariable UUID planId) {
        archivePlanUseCase.execute(currentStudentId(), new PlanId(planId));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{planId}/saved-surahs/{surahRank}")
    public ResponseEntity<Void> saveSurah(@PathVariable UUID planId, @PathVariable int surahRank) {
        saveSurahUseCase.execute(currentStudentId(), new PlanId(planId), surahRank);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{planId}/saved-surahs/{surahRank}")
    public ResponseEntity<Void> unsaveSurah(@PathVariable UUID planId, @PathVariable int surahRank) {
        unsaveSurahUseCase.execute(currentStudentId(), new PlanId(planId), surahRank);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{planId}/sessions/next")
    public SessionResponse nextSession(@PathVariable UUID planId) {
        return SessionResponse.from(
                getNextSessionUseCase.execute(currentStudentId(), new PlanId(planId))
        );
    }

    private StudentId currentStudentId() {
        return new StudentId(currentUserProvider.currentUserId());
    }
}
