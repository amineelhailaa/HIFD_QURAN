package com.quranhifd.backend.identity.domain.values;

import java.util.Locale;

public enum SignupRole {
    STUDENT,
    TEACHER;

    public static SignupRole from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Signup role is required");
        }

        try {
            return SignupRole.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Signup role must be STUDENT or TEACHER");
        }
    }
}
