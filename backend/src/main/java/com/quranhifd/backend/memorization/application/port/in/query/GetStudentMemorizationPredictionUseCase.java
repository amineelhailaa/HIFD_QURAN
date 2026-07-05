package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.MemorizationPredictionResult;

import java.util.UUID;

public interface GetStudentMemorizationPredictionUseCase {
    MemorizationPredictionResult execute(UUID studentId);
}
