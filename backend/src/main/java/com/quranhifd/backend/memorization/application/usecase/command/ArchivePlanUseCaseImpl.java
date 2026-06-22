package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.port.in.command.ArchivePlanUseCase;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ArchivePlanUseCaseImpl implements ArchivePlanUseCase {

    private final MemorizationAccessPolicy accessPolicy;
    private final PlanRepository planRepository;

    public ArchivePlanUseCaseImpl(MemorizationAccessPolicy accessPolicy, PlanRepository planRepository) {
        this.accessPolicy = accessPolicy;
        this.planRepository = planRepository;
    }

    @Override
    @Transactional
    public void execute(StudentId studentId, PlanId planId) {
        Plan plan = accessPolicy.requireOwnedPlan(studentId, planId);
        plan.archive();
        planRepository.save(plan);
    }
}
