package com.quranhifd.backend.memorization.application.exception;

public class PredictionUnavailableException extends RuntimeException {
    public PredictionUnavailableException(String message) {
        super(message);
    }

    public PredictionUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
