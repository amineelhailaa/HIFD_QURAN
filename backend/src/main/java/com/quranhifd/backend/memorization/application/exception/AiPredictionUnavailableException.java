package com.quranhifd.backend.memorization.application.exception;

public class AiPredictionUnavailableException extends RuntimeException {
    public AiPredictionUnavailableException(String message) {
        super(message);
    }

    public AiPredictionUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
