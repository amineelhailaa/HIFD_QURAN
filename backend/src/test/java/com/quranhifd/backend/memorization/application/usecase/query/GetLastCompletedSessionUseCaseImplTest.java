package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.application.service.SessionResultAssembler;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.ReciterId;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class GetLastCompletedSessionUseCaseImplTest {

    private final MemorizationAccessPolicy accessPolicy = mock(MemorizationAccessPolicy.class);
    private final SessionRepository sessionRepository = mock(SessionRepository.class);
    private final SessionResultAssembler sessionResultAssembler = mock(SessionResultAssembler.class);

    private final GetLastCompletedSessionUseCaseImpl useCase = new GetLastCompletedSessionUseCaseImpl(
            accessPolicy, sessionRepository, sessionResultAssembler
    );

    @Test
    void returnsLatestCompletedSessionForOwnedPlan() {
        UUID studentUuid = UUID.randomUUID();
        UUID planUuid = UUID.randomUUID();
        ReciterId reciterId = new ReciterId(UUID.randomUUID());
        Plan plan = mock(Plan.class);
        Session session = mock(Session.class);
        SessionResult expected = new SessionResult(
                UUID.randomUUID(),
                planUuid,
                SessionStatus.FINISHED,
                LocalDateTime.of(2026, 6, 30, 18, 30),
                List.of()
        );

        when(plan.getReciterId()).thenReturn(reciterId);
        when(accessPolicy.requireOwnedPlan(new StudentId(studentUuid), new PlanId(planUuid))).thenReturn(plan);
        when(sessionRepository.findLatestCompletedByPlanId(new PlanId(planUuid))).thenReturn(Optional.of(session));
        when(sessionResultAssembler.toResult(session, reciterId)).thenReturn(expected);

        Optional<SessionResult> actual = useCase.execute(studentUuid, planUuid);

        assertTrue(actual.isPresent());
        assertEquals(expected, actual.get());
    }

    @Test
    void returnsEmptyWhenPlanHasNoCompletedSession() {
        UUID studentUuid = UUID.randomUUID();
        UUID planUuid = UUID.randomUUID();
        Plan plan = mock(Plan.class);

        when(accessPolicy.requireOwnedPlan(new StudentId(studentUuid), new PlanId(planUuid))).thenReturn(plan);
        when(sessionRepository.findLatestCompletedByPlanId(new PlanId(planUuid))).thenReturn(Optional.empty());

        Optional<SessionResult> actual = useCase.execute(studentUuid, planUuid);

        assertFalse(actual.isPresent());
        verifyNoInteractions(sessionResultAssembler);
    }
}
