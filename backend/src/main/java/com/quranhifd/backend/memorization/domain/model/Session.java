package com.quranhifd.backend.memorization.domain.model;

import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.BlockId;
import com.quranhifd.backend.memorization.domain.values.BlockPhase;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Session {

    private final SessionId id;
    private final PlanId planId;
    private SessionStatus status;
    private final List<Block> blocks;
    private final long planAyahStatesVersion;
    private final LocalDateTime createdAt;
    private LocalDateTime completedAt;

    /**
     * Create a new in-progress session. createdAt is supplied by the caller
     * so the domain stays deterministic and testable.
     */
    public Session(SessionId id, PlanId planId, List<Block> blocks,
                   long planAyahStatesVersion, LocalDateTime createdAt) {
        if (blocks == null || blocks.isEmpty()) {
            throw new IllegalArgumentException("blocks must not be empty");
        }
        this.id = id;
        this.planId = planId;
        this.blocks = Collections.unmodifiableList(new ArrayList<>(blocks));
        this.planAyahStatesVersion = planAyahStatesVersion;
        this.status = SessionStatus.IN_PROGRESS;
        this.createdAt = createdAt;
    }

    // Reconstruction constructor for persistence mappers
    public Session(SessionId id, PlanId planId, List<Block> blocks, long planAyahStatesVersion,
                   SessionStatus status, LocalDateTime createdAt, LocalDateTime completedAt) {
        this.id = id;
        this.planId = planId;
        this.blocks = Collections.unmodifiableList(new ArrayList<>(blocks));
        this.planAyahStatesVersion = planAyahStatesVersion;
        this.status = status;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    public void advanceBlock(BlockId blockId, BlockPhase targetPhase) {
        if (status == SessionStatus.FINISHED) {
            throw new IllegalStateException("Cannot advance block in a finished session");
        }
        Block block = blocks.stream()
                .filter(b -> b.getId().equals(blockId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Block not found: " + blockId.id()));
        block.advancePhase(targetPhase);
    }

    public void finish(LocalDateTime completedAt) {
        if (status == SessionStatus.FINISHED) {
            throw new IllegalStateException("Session is already finished");
        }
        boolean allCompleted = blocks.stream().allMatch(b -> b.getPhase() == BlockPhase.COMPLETED);
        if (!allCompleted) {
            throw new IllegalStateException("All blocks must be COMPLETED before finishing the session");
        }
        this.status = SessionStatus.FINISHED;
        this.completedAt = completedAt;
    }

    public AyahRef getLastAyahRef() {
        Block lastBlock = blocks.get(blocks.size() - 1);
        List<AyahRef> refs = lastBlock.getAyahRefs();
        return refs.get(refs.size() - 1);
    }

    public SessionId getId() { return id; }
    public PlanId getPlanId() { return planId; }
    public SessionStatus getStatus() { return status; }
    public List<Block> getBlocks() { return blocks; }
    public long getPlanAyahStatesVersion() { return planAyahStatesVersion; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
}
