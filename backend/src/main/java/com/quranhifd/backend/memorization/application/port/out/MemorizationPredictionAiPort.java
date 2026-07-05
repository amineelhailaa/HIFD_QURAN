package com.quranhifd.backend.memorization.application.port.out;

import com.quranhifd.backend.memorization.application.dto.MemorizationPredictionResult;
import com.quranhifd.backend.memorization.application.dto.StudentMemorizationPredictionProfile;

public interface MemorizationPredictionAiPort {
    MemorizationPredictionResult predict(StudentMemorizationPredictionProfile profile);
}
