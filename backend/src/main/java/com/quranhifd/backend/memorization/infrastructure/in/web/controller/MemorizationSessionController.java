package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.in.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.port.in.command.AbandonSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.AdvanceBlockPhaseUseCase;
import com.quranhifd.backend.memorization.application.port.in.command.CompleteSessionUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetSessionDetailsUseCase;
import com.quranhifd.backend.memorization.domain.values.BlockId;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.AdvanceBlockPhaseRequest;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.BlockResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.SessionResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
                getSessionDetailsUseCase.execute(currentStudentId(), new SessionId(sessionId))
        );
    }

    @PatchMapping("/{sessionId}/blocks/{blockId}/phase")
    public BlockResponse advanceBlockPhase(
            @PathVariable UUID sessionId,
            @PathVariable UUID blockId,
            @RequestBody AdvanceBlockPhaseRequest request
    ) {
        return BlockResponse.from(advanceBlockPhaseUseCase.execute(
                currentStudentId(),
                new SessionId(sessionId),
                new BlockId(blockId),
                request.targetPhase()
        ));
    }

    @PostMapping("/{sessionId}/complete")
    public ResponseEntity<Void> completeSession(@PathVariable UUID sessionId) {
        completeSessionUseCase.execute(currentStudentId(), new SessionId(sessionId));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{sessionId}/abandon")
    public ResponseEntity<Void> abandonSession(@PathVariable UUID sessionId) {
        abandonSessionUseCase.execute(currentStudentId(), new SessionId(sessionId));
        return ResponseEntity.noContent().build();
    }

    private StudentId currentStudentId() {
        return new StudentId(currentUserProvider.currentUserId());
    }
}
