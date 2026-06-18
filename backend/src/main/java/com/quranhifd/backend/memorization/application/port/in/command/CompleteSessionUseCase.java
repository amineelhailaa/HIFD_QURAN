package com.quranhifd.backend.memorization.application.port.in.command;

import com.quranhifd.backend.memorization.domain.values.SessionId;

public interface CompleteSessionUseCase {
    void execute(SessionId sessionId);
}
