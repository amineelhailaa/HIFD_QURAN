package com.quranhifd.backend.memorization.application.dto;

import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record PlanDetailsResult(
        UUID planId,
        PlanStatus status,
        Direction direction,
        UUID reciterId,
        int ayahsPerBlock,
        int blocksPerSession,
        Integer currentSurahRank,
        Integer currentAyahRank,
        int totalMemorized,
        int totalSkipped,
        LocalDateTime createdAt
) { }
