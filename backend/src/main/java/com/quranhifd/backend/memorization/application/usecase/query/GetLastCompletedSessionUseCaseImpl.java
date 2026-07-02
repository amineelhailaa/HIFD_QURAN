package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetLastCompletedSessionUseCase;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.application.service.SessionResultAssembler;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.util.Optional;
import java.util.UUID;

public class GetLastCompletedSessionUseCaseImpl implements GetLastCompletedSessionUseCase {

    private final MemorizationAccessPolicy accessPolicy;
    private final SessionRepository sessionRepository;
    private final SessionResultAssembler sessionResultAssembler;

    public GetLastCompletedSessionUseCaseImpl(MemorizationAccessPolicy accessPolicy,
                                              SessionRepository sessionRepository,
                                              SessionResultAssembler sessionResultAssembler) {
        this.accessPolicy = accessPolicy;
        this.sessionRepository = sessionRepository;
        this.sessionResultAssembler = sessionResultAssembler;
    }

    @Override
    public Optional<SessionResult> execute(UUID studentId, UUID planId) {
        StudentId sId = new StudentId(studentId);
        PlanId pId = new PlanId(planId);
        Plan plan = accessPolicy.requireOwnedPlan(sId, pId);

        return sessionRepository.findLatestCompletedByPlanId(pId)
                .map(session -> sessionResultAssembler.toResult(session, plan.getReciterId()));
    }
}
