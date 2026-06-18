package com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa;

import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.BlockEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BlockJpaRepository extends JpaRepository<BlockEntity, UUID> {
    List<BlockEntity> findBySessionIdOrderByBlockOrder(UUID sessionId);
    void deleteBySessionId(UUID sessionId);
}
