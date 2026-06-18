package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.domain.values.PlanId;

public interface GetNextSessionUseCase {
    SessionResult execute(PlanId planId);
}
