package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;

import java.util.Optional;
import java.util.UUID;

public interface GetActivePlanUseCase {
    Optional<PlanSummaryResult> execute(UUID studentId);
}