package com.quranhifd.backend.memorization.application.dto;

import com.quranhifd.backend.memorization.domain.values.Direction;

import java.util.UUID;

public record CreatePlanInput(UUID studentId, UUID reciterId, Direction direction, int ayahsPerBlock, int blocksPerSession) {
    public CreatePlanInput {
        if (studentId == null) throw new IllegalArgumentException("studentId must not be null");
        if (reciterId == null) throw new IllegalArgumentException("reciterId must not be null");
        if (direction == null) throw new IllegalArgumentException("direction must not be null");
        if (ayahsPerBlock < 1 || ayahsPerBlock > 20) throw new IllegalArgumentException("ayahsPerBlock 1-20");
        if (blocksPerSession < 1 || blocksPerSession > 10) throw new IllegalArgumentException("blocksPerSession 1-10");
    }
}
