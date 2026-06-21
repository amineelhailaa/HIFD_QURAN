package com.quranhifd.backend.memorization.application.exception;

import com.quranhifd.backend.memorization.domain.values.StudentId;

public class ActivePlanExistsException extends RuntimeException {
    private final StudentId studentId;

    public ActivePlanExistsException(StudentId studentId) {
        super("Student " + studentId.value() + " already has an IN_PROGRESS plan; "
                + "complete or reset it before creating a new one");
        this.studentId = studentId;
    }

    public StudentId getStudentId() { return studentId; }
}
