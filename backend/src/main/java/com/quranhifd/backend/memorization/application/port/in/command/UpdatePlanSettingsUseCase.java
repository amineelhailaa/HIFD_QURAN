package com.quranhifd.backend.memorization.application.port.in.command;

import com.quranhifd.backend.memorization.application.dto.PlanDetailsResult;
import com.quranhifd.backend.memorization.application.dto.UpdatePlanSettingsInput;

public interface UpdatePlanSettingsUseCase {
    PlanDetailsResult execute(UpdatePlanSettingsInput input);
}
