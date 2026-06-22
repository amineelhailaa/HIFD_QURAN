package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.DashboardResult;
import com.quranhifd.backend.memorization.domain.values.StudentId;

public interface GetMemorizationDashboardUseCase {
    DashboardResult execute(StudentId studentId);
}
