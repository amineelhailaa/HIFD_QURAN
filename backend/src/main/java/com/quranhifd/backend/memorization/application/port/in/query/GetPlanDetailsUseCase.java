package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.PlanDetailsResult;

import java.util.UUID;

public interface GetPlanDetailsUseCase {
    PlanDetailsResult execute(UUID studentId, UUID planId);
}