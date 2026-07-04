package com.quranhifd.backend.memorization.application.dto;

import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record PlanSummaryResult(
        UUID planId,
        PlanStatus status,
        Direction direction,
        UUID reciterId,
        int ayahsPerBlock,
        int blocksPerSession,
        Integer currentSurahRank,
        Integer currentAyahRank,
        LocalDateTime createdAt
) { }
