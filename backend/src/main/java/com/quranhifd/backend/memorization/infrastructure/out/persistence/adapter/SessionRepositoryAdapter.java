package com.quranhifd.backend.memorization.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.BlockEntity;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.SessionEntity;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa.BlockJpaRepository;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa.SessionJpaRepository;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.mapper.SessionMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SessionRepositoryAdapter implements SessionRepository {

    private final SessionJpaRepository jpaRepository;
    private final BlockJpaRepository blockJpaRepository;
    private final SessionMapper mapper;

    public SessionRepositoryAdapter(SessionJpaRepository jpaRepository,
                                    BlockJpaRepository blockJpaRepository,
                                    SessionMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.blockJpaRepository = blockJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Session save(Session session) {
        SessionEntity entity = mapper.toEntity(session);
        entity = jpaRepository.save(entity);

        blockJpaRepository.deleteBySessionId(session.getId().id());
        List<BlockEntity> blockEntities = mapper.toBlockEntities(session);
        blockJpaRepository.saveAll(blockEntities);

        List<BlockEntity> savedBlocks = blockJpaRepository.findBySessionIdOrderByBlockOrder(session.getId().id());
        return mapper.toDomain(entity, savedBlocks);
    }

    @Override
    public Optional<Session> findById(SessionId id) {
        return jpaRepository.findById(id.id()).map(entity -> {
            List<BlockEntity> blocks = blockJpaRepository.findBySessionIdOrderByBlockOrder(id.id());
            return mapper.toDomain(entity, blocks);
        });
    }

    @Override
    public Optional<Session> findActiveByPlanId(PlanId planId) {
        return jpaRepository.findTopByPlanIdAndStatusOrderByCreatedAtDesc(
                planId.id(), SessionStatus.IN_PROGRESS.name()
        ).map(entity -> {
            List<BlockEntity> blocks = blockJpaRepository.findBySessionIdOrderByBlockOrder(entity.getId());
            return mapper.toDomain(entity, blocks);
        });
    }

    @Override
    public List<Session> findAllByPlanId(PlanId planId) {
        List<SessionEntity> entities = jpaRepository.findAllByPlanId(planId.id());
        return entities.stream().map(entity -> {
            List<BlockEntity> blocks = blockJpaRepository.findBySessionIdOrderByBlockOrder(entity.getId());
            return mapper.toDomain(entity, blocks);
        }).toList();
    }

    @Override
    public void delete(Session session) {
        blockJpaRepository.deleteBySessionId(session.getId().id());
        jpaRepository.deleteById(session.getId().id());
    }
}
