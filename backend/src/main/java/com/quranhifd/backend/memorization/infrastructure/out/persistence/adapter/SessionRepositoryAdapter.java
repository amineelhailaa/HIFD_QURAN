package com.quranhifd.backend.memorization.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.SessionEntity;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa.SessionJpaRepository;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.mapper.SessionMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SessionRepositoryAdapter implements SessionRepository {

    private final SessionJpaRepository jpaRepository;
    private final SessionMapper mapper;

    public SessionRepositoryAdapter(SessionJpaRepository jpaRepository,
                                    SessionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Session save(Session session) {
        SessionEntity entity = mapper.toEntity(session);
        entity = jpaRepository.save(entity);
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<Session> findById(SessionId id) {
        return jpaRepository.findById(id.id()).map(mapper::toDomain);
    }

    @Override
    public Optional<Session> findActiveByPlanId(PlanId planId) {
        return jpaRepository.findTopByPlanIdAndStatusOrderByCreatedAtDesc(
                planId.id(), SessionStatus.IN_PROGRESS.name()
        ).map(mapper::toDomain);
    }

    @Override
    public Optional<Session> findLatestCompletedByPlanId(PlanId planId) {
        return jpaRepository.findTopByPlanIdAndStatusAndCompletedAtIsNotNullOrderByCompletedAtDescCreatedAtDesc(
                planId.id(), SessionStatus.FINISHED.name()
        ).map(mapper::toDomain);
    }

    @Override
    public List<Session> findAllByPlanId(PlanId planId) {
        List<SessionEntity> entities = jpaRepository.findAllByPlanId(planId.id());
        return entities.stream().map(mapper::toDomain).toList();
    }

    @Override
    public void delete(Session session) {
        jpaRepository.deleteById(session.getId().id());
    }
}
