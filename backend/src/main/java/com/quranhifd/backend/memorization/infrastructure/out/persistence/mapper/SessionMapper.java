package com.quranhifd.backend.memorization.infrastructure.out.persistence.mapper;

import com.quranhifd.backend.memorization.domain.model.Block;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.BlockEntity;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.SessionEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SessionMapper {

    private final BlockMapper blockMapper;

    public SessionMapper(BlockMapper blockMapper) {
        this.blockMapper = blockMapper;
    }

    public Session toDomain(SessionEntity entity) {
        List<Block> blocks = entity.getBlocks().stream()
                .map(blockMapper::toDomain)
                .toList();

        return new Session(
                new SessionId(entity.getId()),
                new PlanId(entity.getPlanId()),
                blocks,
                entity.getPlanAyahStatesVersion(),
                SessionStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt(),
                entity.getCompletedAt()
        );
    }

    public SessionEntity toEntity(Session session) {
        SessionEntity entity = new SessionEntity();
        entity.setId(session.getId().id());
        entity.setPlanId(session.getPlanId().id());
        entity.setStatus(session.getStatus().name());
        entity.setPlanAyahStatesVersion(session.getPlanAyahStatesVersion());
        entity.setCreatedAt(session.getCreatedAt());
        entity.setCompletedAt(session.getCompletedAt());

        List<BlockEntity> blockEntities = session.getBlocks().stream()
                .map(block -> {
                    BlockEntity be = blockMapper.toEntity(block);
                    be.setSession(entity);
                    return be;
                })
                .toList();
        entity.setBlocks(blockEntities);

        return entity;
    }
}
