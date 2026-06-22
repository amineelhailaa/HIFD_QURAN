package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.Mockito.*;

class AbandonSessionUseCaseImplTest {
    private final MemorizationAccessPolicy accessPolicy = mock(MemorizationAccessPolicy.class);
    private final SessionRepository sessionRepository = mock(SessionRepository.class);
    private final AbandonSessionUseCaseImpl useCase = new AbandonSessionUseCaseImpl(accessPolicy, sessionRepository);

    @Test
    void deletesOwnedSession() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        SessionId sessionId = new SessionId(UUID.randomUUID());
        Session session = mock(Session.class);

        when(accessPolicy.requireOwnedSession(studentId, sessionId)).thenReturn(session);

        useCase.execute(studentId, sessionId);

        verify(sessionRepository).delete(session);
    }
}
