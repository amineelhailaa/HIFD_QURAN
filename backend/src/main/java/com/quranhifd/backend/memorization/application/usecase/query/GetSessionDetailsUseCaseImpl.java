package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetSessionDetailsUseCase;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.application.service.SessionResultAssembler;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.stereotype.Service;

@Service
public class GetSessionDetailsUseCaseImpl implements GetSessionDetailsUseCase {

    private final MemorizationAccessPolicy accessPolicy;
    private final SessionResultAssembler sessionResultAssembler;

    public GetSessionDetailsUseCaseImpl(MemorizationAccessPolicy accessPolicy,
                                        SessionResultAssembler sessionResultAssembler) {
        this.accessPolicy = accessPolicy;
        this.sessionResultAssembler = sessionResultAssembler;
    }

    @Override
    public SessionResult execute(StudentId studentId, SessionId sessionId) {
        MemorizationAccessPolicy.OwnedSession owned =
                accessPolicy.requireOwnedSessionWithPlan(studentId, sessionId);
        return sessionResultAssembler.toResult(owned.session(), owned.plan().getReciterId());
    }
}
