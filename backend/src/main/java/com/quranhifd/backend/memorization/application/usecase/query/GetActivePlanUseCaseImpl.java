package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetActivePlanUseCase;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetActivePlanUseCaseImpl implements GetActivePlanUseCase {

    private final PlanRepository planRepository;

    public GetActivePlanUseCaseImpl(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Override
    public Optional<PlanSummaryResult> execute(StudentId studentId) {
        return planRepository.findAllByStudentId(studentId).stream()
                .filter(p -> p.getStatus() == PlanStatus.IN_PROGRESS)
                .findFirst()
                .map(ListStudentPlansUseCaseImpl::toSummary);
    }
}
