package com.quranhifd.backend.memorization.application.dto;

import java.util.UUID;

public record UpdatePlanSettingsInput(
        UUID studentId,
        UUID planId,
        UUID reciterId,
        int ayahsPerBlock,
        int blocksPerSession
) {
    public UpdatePlanSettingsInput {
        if (studentId == null) throw new IllegalArgumentException("studentId must not be null");
        if (planId == null) throw new IllegalArgumentException("planId must not be null");
        if (reciterId == null) throw new IllegalArgumentException("reciterId must not be null");
        if (ayahsPerBlock < 1 || ayahsPerBlock > 20) throw new IllegalArgumentException("ayahsPerBlock 1-20");
        if (blocksPerSession < 1 || blocksPerSession > 10) throw new IllegalArgumentException("blocksPerSession 1-10");
    }
}
