package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;

import java.util.UUID;

public interface AdminGetStudentProgressUseCase {
    PlanProgressResult execute(UUID studentId, UUID planId);
}