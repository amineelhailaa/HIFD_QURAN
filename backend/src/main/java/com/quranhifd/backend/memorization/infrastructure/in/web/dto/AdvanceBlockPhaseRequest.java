package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.domain.values.BlockPhase;

public record AdvanceBlockPhaseRequest(BlockPhase targetPhase) {
}
