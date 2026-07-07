package com.quranhifd.backend.memorization.application.exception;

import com.quranhifd.backend.memorization.domain.values.PlanId;

public class InsufficientPredictionDataException extends RuntimeException {
    public InsufficientPredictionDataException(PlanId planId) {
        super("Not enough completed memorization history to predict progress for plan: " + planId.id());
    }
}
