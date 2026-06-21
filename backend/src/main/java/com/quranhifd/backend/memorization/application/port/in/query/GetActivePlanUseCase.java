package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.util.Optional;

public interface GetActivePlanUseCase {
    Optional<PlanSummaryResult> execute(StudentId studentId);
}
