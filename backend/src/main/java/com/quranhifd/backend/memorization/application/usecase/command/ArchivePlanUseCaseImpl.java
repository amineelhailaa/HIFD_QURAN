package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.port.in.command.ArchivePlanUseCase;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.util.UUID;

public class ArchivePlanUseCaseImpl implements ArchivePlanUseCase {

    private final MemorizationAccessPolicy accessPolicy;
    private final PlanRepository planRepository;

    public ArchivePlanUseCaseImpl(MemorizationAccessPolicy accessPolicy, PlanRepository planRepository) {
        this.accessPolicy = accessPolicy;
        this.planRepository = planRepository;
    }

    @Override
    public void execute(UUID studentId, UUID planId) {
        StudentId sId = new StudentId(studentId);
        PlanId pId = new PlanId(planId);
        Plan plan = accessPolicy.requireOwnedPlan(sId, pId);
        plan.archive();
        planRepository.save(plan);
    }
}