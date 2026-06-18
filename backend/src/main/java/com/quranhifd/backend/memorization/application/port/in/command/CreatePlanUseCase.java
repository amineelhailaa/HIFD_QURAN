package com.quranhifd.backend.memorization.application.port.in.command;

import com.quranhifd.backend.memorization.application.dto.CreatePlanInput;
import com.quranhifd.backend.memorization.domain.values.PlanId;

public interface CreatePlanUseCase {
    PlanId execute(CreatePlanInput input);
}
