package com.quranhifd.backend.memorization.application.port.in.command;

import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

public interface CompleteSessionUseCase {
    void execute(StudentId studentId, SessionId sessionId);
}
