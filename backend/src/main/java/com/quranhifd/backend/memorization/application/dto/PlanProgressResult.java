package com.quranhifd.backend.memorization.application.dto;

import com.quranhifd.backend.memorization.domain.values.PlanStatus;

import java.util.UUID;

public record PlanProgressResult(UUID planId, PlanStatus status,
                                 int totalMemorized, int totalSkipped,
                                 Integer currentSurahRank, Integer currentAyahRank,
                                 int remainingAyahs, double completionPct) { }
