package com.quranhifd.backend.memorization.domain.exception;

import com.quranhifd.backend.memorization.domain.values.BlockPhase;

public class InvalidPhaseTransitionException extends RuntimeException {
    private final BlockPhase from;
    private final BlockPhase to;

    public InvalidPhaseTransitionException(BlockPhase from, BlockPhase to) {
        super("Invalid phase transition: " + from + " -> " + to);
        this.from = from;
        this.to = to;
    }

    public BlockPhase getFrom() { return from; }
    public BlockPhase getTo() { return to; }
}
