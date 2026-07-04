package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.application.port.in.query.AdminGetStudentProgressUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetPlanProgressUseCase;

import java.util.UUID;

public class AdminGetStudentProgressUseCaseImpl implements AdminGetStudentProgressUseCase {
    private final GetPlanProgressUseCase getPlanProgressUseCase;

    public AdminGetStudentProgressUseCaseImpl(GetPlanProgressUseCase getPlanProgressUseCase) {
        this.getPlanProgressUseCase = getPlanProgressUseCase;
    }

    @Override
    public PlanProgressResult execute(UUID studentId, UUID planId) {
        return getPlanProgressUseCase.execute(studentId, planId);
    }
}