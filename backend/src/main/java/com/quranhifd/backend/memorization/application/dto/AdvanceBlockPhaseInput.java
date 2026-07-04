package com.quranhifd.backend.memorization.application.dto;

import com.quranhifd.backend.memorization.domain.values.BlockPhase;

import java.util.UUID;

public record AdvanceBlockPhaseInput(
        UUID studentId,
        UUID sessionId,
        UUID blockId,
        BlockPhase targetPhase
) {
    public AdvanceBlockPhaseInput {
        if (studentId == null) {
            throw new IllegalArgumentException("studentId must not be null");
        }
        if (sessionId == null) {
            throw new IllegalArgumentException("sessionId must not be null");
        }
        if (blockId == null) {
            throw new IllegalArgumentException("blockId must not be null");
        }
        if (targetPhase == null) {
            throw new IllegalArgumentException("targetPhase must not be null");
        }
    }
}
