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
import org.springframework.stereotype.Service;

@Service
public class MemorizationAccessPolicy {

    private final PlanRepository planRepository;
    private final SessionRepository sessionRepository;

    public MemorizationAccessPolicy(PlanRepository planRepository, SessionRepository sessionRepository) {
        this.planRepository = planRepository;
        this.sessionRepository = sessionRepository;
    }

    public Plan requireOwnedPlan(StudentId studentId, PlanId planId) {
        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new PlanNotFoundException(planId));

        if (!plan.getStudentId().equals(studentId)) {
            throw new PlanNotFoundException(planId);
        }

        return plan;
    }

    public Session requireOwnedSession(StudentId studentId, SessionId sessionId) {
        return requireOwnedSessionWithPlan(studentId, sessionId).session();
    }

    public OwnedSession requireOwnedSessionWithPlan(StudentId studentId, SessionId sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException(sessionId));
        Plan plan = requireOwnedPlan(studentId, session.getPlanId());
        return new OwnedSession(session, plan);
    }

    public record OwnedSession(Session session, Plan plan) { }
}
