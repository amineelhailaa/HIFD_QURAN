package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

public interface GetNextSessionUseCase {
    SessionResult execute(StudentId studentId, PlanId planId);
}
