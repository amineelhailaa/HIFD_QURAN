package com.quranhifd.backend.memorization.application.port.out;

import com.quranhifd.backend.memorization.application.dto.ProgressPredictionInput;
import com.quranhifd.backend.memorization.application.dto.ProgressPredictionResult;

public interface ProgressPredictionPort {
    ProgressPredictionResult predict(ProgressPredictionInput input);
}
