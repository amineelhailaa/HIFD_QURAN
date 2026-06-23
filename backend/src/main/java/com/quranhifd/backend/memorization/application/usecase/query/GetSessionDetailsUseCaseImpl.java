package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetSessionDetailsUseCase;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.application.service.SessionResultAssembler;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.util.UUID;

public class GetSessionDetailsUseCaseImpl implements GetSessionDetailsUseCase {

    private final MemorizationAccessPolicy accessPolicy;
    private final SessionResultAssembler sessionResultAssembler;

    public GetSessionDetailsUseCaseImpl(MemorizationAccessPolicy accessPolicy,
                                        SessionResultAssembler sessionResultAssembler) {
        this.accessPolicy = accessPolicy;
        this.sessionResultAssembler = sessionResultAssembler;
    }

    @Override
    public SessionResult execute(UUID studentId, UUID sessionId) {
        MemorizationAccessPolicy.OwnedSession owned =
                accessPolicy.requireOwnedSessionWithPlan(new StudentId(studentId), new SessionId(sessionId));
        return sessionResultAssembler.toResult(owned.session(), owned.plan().getReciterId());
    }
}