package com.quranhifd.backend.memorization.application.exception;

import java.util.UUID;

public class InsufficientPredictionDataException extends RuntimeException {
    public InsufficientPredictionDataException(UUID studentId) {
        super("Student does not have enough completed memorization sessions for prediction: " + studentId);
    }
}
