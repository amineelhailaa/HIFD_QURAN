package com.quranhifd.backend.memorization.application.service;

import com.quranhifd.backend.memorization.application.exception.PlanNotFoundException;
import com.quranhifd.backend.memorization.application.exception.SessionNotFoundException;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MemorizationAccessPolicyTest {

    private final PlanRepository planRepository = mock(PlanRepository.class);
    private final SessionRepository sessionRepository = mock(SessionRepository.class);

    private final MemorizationAccessPolicy policy =
            new MemorizationAccessPolicy(planRepository, sessionRepository);

    @Test
    void requireOwnedPlanReturnsPlanWhenOwnedByStudent() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        PlanId planId = new PlanId(UUID.randomUUID());
        Plan plan = mock(Plan.class);
        when(plan.getStudentId()).thenReturn(studentId);
        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));

        assertSame(plan, policy.requireOwnedPlan(studentId, planId));
    }

    @Test
    void requireOwnedPlanThrowsWhenPlanMissing() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        PlanId planId = new PlanId(UUID.randomUUID());
        when(planRepository.findById(planId)).thenReturn(Optional.empty());

        assertThrows(PlanNotFoundException.class, () -> policy.requireOwnedPlan(studentId, planId));
    }

    @Test
    void requireOwnedPlanThrowsWhenPlanBelongsToAnotherStudent() {
        StudentId attacker = new StudentId(UUID.randomUUID());
        StudentId owner = new StudentId(UUID.randomUUID());
        PlanId planId = new PlanId(UUID.randomUUID());
        Plan plan = mock(Plan.class);
        when(plan.getStudentId()).thenReturn(owner);
        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));

        assertThrows(PlanNotFoundException.class, () -> policy.requireOwnedPlan(attacker, planId));
    }

    @Test
    void requireOwnedSessionReturnsSessionWhenParentPlanOwned() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        PlanId planId = new PlanId(UUID.randomUUID());
        SessionId sessionId = new SessionId(UUID.randomUUID());
        Session session = mock(Session.class);
        when(session.getPlanId()).thenReturn(planId);
        Plan plan = mock(Plan.class);
        when(plan.getStudentId()).thenReturn(studentId);
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));

        MemorizationAccessPolicy.OwnedSession owned = policy.requireOwnedSessionWithPlan(studentId, sessionId);
        assertSame(session, owned.session());
        assertSame(plan, owned.plan());
    }

    @Test
    void requireOwnedSessionThrowsWhenSessionMissing() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        SessionId sessionId = new SessionId(UUID.randomUUID());
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.empty());

        assertThrows(SessionNotFoundException.class, () -> policy.requireOwnedSession(studentId, sessionId));
    }

    @Test
    void requireOwnedSessionThrowsWhenParentPlanBelongsToAnotherStudent() {
        StudentId attacker = new StudentId(UUID.randomUUID());
        StudentId owner = new StudentId(UUID.randomUUID());
        PlanId planId = new PlanId(UUID.randomUUID());
        SessionId sessionId = new SessionId(UUID.randomUUID());
        Session session = mock(Session.class);
        when(session.getPlanId()).thenReturn(planId);
        Plan plan = mock(Plan.class);
        when(plan.getStudentId()).thenReturn(owner);
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));

        assertThrows(PlanNotFoundException.class, () -> policy.requireOwnedSession(attacker, sessionId));
    }
}
