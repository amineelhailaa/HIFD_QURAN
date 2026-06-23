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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/memorization/sessions")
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
    public SessionResponse getSession(@PathVariable UUID sessionId) {
        return SessionResponse.from(
                getSessionDetailsUseCase.execute(currentStudentId(), sessionId)
        );
    }

    @PatchMapping("/{sessionId}/blocks/{blockId}/phase")
    public BlockResponse advanceBlockPhase(
            @PathVariable UUID sessionId,
            @PathVariable UUID blockId,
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
    public ResponseEntity<Void> completeSession(@PathVariable UUID sessionId) {
        completeSessionUseCase.execute(currentStudentId(), sessionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{sessionId}/abandon")
    public ResponseEntity<Void> abandonSession(@PathVariable UUID sessionId) {
        abandonSessionUseCase.execute(currentStudentId(), sessionId);
        return ResponseEntity.noContent().build();
    }

    private UUID currentStudentId() {
        return currentUserProvider.currentUserId();
    }
}