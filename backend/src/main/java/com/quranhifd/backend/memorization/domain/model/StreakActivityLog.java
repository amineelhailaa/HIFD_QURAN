package com.quranhifd.backend.memorization.domain.model;

import com.quranhifd.backend.memorization.domain.values.StudentId;
import java.time.LocalDate;
import java.util.Objects;

public record StreakActivityLog(StudentId studentId, LocalDate date) {
    public StreakActivityLog {
        Objects.requireNonNull(studentId, "studentId must not be null");
        Objects.requireNonNull(date, "date must not be null");
    }
}
