package com.quranhifd.backend.memorization.application.exception;

import java.util.UUID;

public class MissingMemorizationPlanException extends RuntimeException {
    public MissingMemorizationPlanException(UUID studentId) {
        super("Student has no active memorization plan: " + studentId);
    }
}
