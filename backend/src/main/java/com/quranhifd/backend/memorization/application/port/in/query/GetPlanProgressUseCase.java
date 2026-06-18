package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.domain.values.PlanId;

public interface GetPlanProgressUseCase {
    PlanProgressResult execute(PlanId planId);
}
