package com.quranhifd.backend.memorization.domain.model;

import com.quranhifd.backend.memorization.domain.exception.InvalidPhaseTransitionException;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.BlockId;
import com.quranhifd.backend.memorization.domain.values.BlockPhase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Block {

    private final BlockId id;
    private final List<AyahRef> ayahRefs;
    private BlockPhase phase;
    private final int order;

    public Block(BlockId id, List<AyahRef> ayahRefs, int order) {
        if (ayahRefs == null || ayahRefs.isEmpty()) {
            throw new IllegalArgumentException("ayahRefs must not be empty");
        }
        if (order < 0) {
            throw new IllegalArgumentException("order must be >= 0");
        }
        this.id = id;
        this.ayahRefs = Collections.unmodifiableList(new ArrayList<>(ayahRefs));
        this.phase = BlockPhase.LEARN;
        this.order = order;
    }

    // Reconstruction constructor for persistence mappers
    public Block(BlockId id, List<AyahRef> ayahRefs, BlockPhase phase, int order) {
        this.id = id;
        this.ayahRefs = Collections.unmodifiableList(new ArrayList<>(ayahRefs));
        this.phase = phase;
        this.order = order;
    }

    public void advancePhase(BlockPhase target) {
        if (!isValidTransition(this.phase, target)) {
            throw new InvalidPhaseTransitionException(this.phase, target);
        }
        this.phase = target;
    }

    private boolean isValidTransition(BlockPhase from, BlockPhase to) {
        return switch (from) {
            case LEARN -> to == BlockPhase.PRACTICE;
            case PRACTICE -> to == BlockPhase.TEST;
            case TEST -> to == BlockPhase.COMPLETED;
            case COMPLETED -> false;
        };
    }

    public boolean isFirst() {
        return order == 0;
    }

    public boolean isLast(int totalBlocks) {
        return order == totalBlocks - 1;
    }

    public BlockId getId() { return id; }
    public List<AyahRef> getAyahRefs() { return ayahRefs; }
    public BlockPhase getPhase() { return phase; }
    public int getOrder() { return order; }
}
