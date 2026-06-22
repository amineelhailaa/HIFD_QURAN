package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.PlanDetailsResult;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

public interface GetPlanDetailsUseCase {
    PlanDetailsResult execute(StudentId studentId, PlanId planId);
}
