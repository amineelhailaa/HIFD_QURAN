package com.quranhifd.backend.memorization.domain.repository;

import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.SessionId;

import java.util.List;
import java.util.Optional;

public interface SessionRepository {
    Session save(Session session);
    Optional<Session> findById(SessionId id);
    Optional<Session> findActiveByPlanId(PlanId planId);
    Optional<Session> findLatestCompletedByPlanId(PlanId planId);
    List<Session> findAllByPlanId(PlanId planId);
    void delete(Session session);
}
