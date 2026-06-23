package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.port.in.command.AbandonSessionUseCase;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.util.UUID;

public class AbandonSessionUseCaseImpl implements AbandonSessionUseCase {

    private final MemorizationAccessPolicy accessPolicy;
    private final SessionRepository sessionRepository;

    public AbandonSessionUseCaseImpl(MemorizationAccessPolicy accessPolicy, SessionRepository sessionRepository) {
        this.accessPolicy = accessPolicy;
        this.sessionRepository = sessionRepository;
    }

    @Override
    public void execute(UUID studentId, UUID sessionId) {
        StudentId sId = new StudentId(studentId);
        SessionId sessId = new SessionId(sessionId);
        Session session = accessPolicy.requireOwnedSession(sId, sessId);
        sessionRepository.delete(session);
    }
}