package com.quranhifd.backend.memorization.domain.values;

public record AyahsPerBlock(int value) {
    public AyahsPerBlock {
        if (value < 1 || value > 20) {
            throw new IllegalArgumentException("ayahsPerBlock must be between 1 and 20");
        }
    }
}
