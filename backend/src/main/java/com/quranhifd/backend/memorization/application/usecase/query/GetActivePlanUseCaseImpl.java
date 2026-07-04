package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetActivePlanUseCase;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.util.Optional;
import java.util.UUID;

public class GetActivePlanUseCaseImpl implements GetActivePlanUseCase {

    private final PlanRepository planRepository;

    public GetActivePlanUseCaseImpl(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Override
    public Optional<PlanSummaryResult> execute(UUID studentId) {
        return planRepository.findAllByStudentId(new StudentId(studentId)).stream()
                .filter(p -> p.getStatus() == PlanStatus.IN_PROGRESS)
                .findFirst()
                .map(ListStudentPlansUseCaseImpl::toSummary);
    }
}