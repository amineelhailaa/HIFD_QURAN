package com.quranhifd.backend.memorization.domain.values;

public record BlocksPerSession(int value) {
    public BlocksPerSession {
        if (value < 1 || value > 10) {
            throw new IllegalArgumentException("blocksPerSession must be between 1 and 10");
        }
    }
}
