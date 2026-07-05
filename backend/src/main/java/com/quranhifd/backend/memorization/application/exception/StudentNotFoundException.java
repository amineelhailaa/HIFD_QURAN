package com.quranhifd.backend.memorization.application.exception;

import java.util.UUID;

public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(UUID studentId) {
        super("Student not found: " + studentId);
    }
}
