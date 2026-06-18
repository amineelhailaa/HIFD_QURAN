package com.quranhifd.backend.memorization.infrastructure.out.persistence.mapper;

import com.quranhifd.backend.memorization.domain.model.Block;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.BlockId;
import com.quranhifd.backend.memorization.domain.values.BlockPhase;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.BlockEntity;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class BlockMapper {

    private final ObjectMapper objectMapper;

    public BlockMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Block toDomain(BlockEntity entity) {
        List<AyahRef> refs = deserializeAyahRefs(entity.getAyahRefs());
        return new Block(
                new BlockId(entity.getId()),
                refs,
                BlockPhase.valueOf(entity.getPhase()),
                entity.getBlockOrder()
        );
    }

    public BlockEntity toEntity(Block block, UUID sessionId) {
        BlockEntity entity = new BlockEntity();
        entity.setId(block.getId().id());
        entity.setSessionId(sessionId);
        entity.setAyahRefs(serializeAyahRefs(block.getAyahRefs()));
        entity.setPhase(block.getPhase().name());
        entity.setBlockOrder(block.getOrder());
        return entity;
    }

    private String serializeAyahRefs(List<AyahRef> refs) {
        try {
            return objectMapper.writeValueAsString(refs);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize ayahRefs", e);
        }
    }

    private List<AyahRef> deserializeAyahRefs(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<List<AyahRef>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize ayahRefs", e);
        }
    }
}
