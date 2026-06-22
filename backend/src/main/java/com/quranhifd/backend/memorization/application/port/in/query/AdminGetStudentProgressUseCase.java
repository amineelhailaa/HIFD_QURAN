package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

public interface AdminGetStudentProgressUseCase {
    PlanProgressResult execute(StudentId studentId, PlanId planId);
}
