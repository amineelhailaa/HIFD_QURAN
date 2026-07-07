package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.ProgressPredictionResult;

import java.util.UUID;

public interface GetProgressPredictionUseCase {
    ProgressPredictionResult execute(UUID studentId, UUID planId);
}
