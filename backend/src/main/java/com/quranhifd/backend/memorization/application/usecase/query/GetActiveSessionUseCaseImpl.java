package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetActiveSessionUseCase;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.application.service.SessionResultAssembler;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetActiveSessionUseCaseImpl implements GetActiveSessionUseCase {

    private final MemorizationAccessPolicy accessPolicy;
    private final SessionRepository sessionRepository;
    private final SessionResultAssembler sessionResultAssembler;

    public GetActiveSessionUseCaseImpl(MemorizationAccessPolicy accessPolicy,
                                       SessionRepository sessionRepository,
                                       SessionResultAssembler sessionResultAssembler) {
        this.accessPolicy = accessPolicy;
        this.sessionRepository = sessionRepository;
        this.sessionResultAssembler = sessionResultAssembler;
    }

    @Override
    public Optional<SessionResult> execute(StudentId studentId, PlanId planId) {
        Plan plan = accessPolicy.requireOwnedPlan(studentId, planId);
        return sessionRepository.findActiveByPlanId(planId)
                .map(session -> sessionResultAssembler.toResult(session, plan.getReciterId()));
    }
}
