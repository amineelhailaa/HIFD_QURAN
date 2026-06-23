package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.DashboardResult;

import java.util.UUID;

public interface GetMemorizationDashboardUseCase {
    DashboardResult execute(UUID studentId);
}