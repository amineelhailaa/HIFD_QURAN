package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.domain.values.Direction;

import java.util.UUID;

public record CreatePlanRequest(
        UUID reciterId,
        Direction direction,
        int ayahsPerBlock,
        int blocksPerSession
) {
}
