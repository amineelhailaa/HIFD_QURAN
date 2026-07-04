package com.quranhifd.backend.memorization.application.port.in.command;

import java.util.UUID;

public interface AbandonSessionUseCase {
    void execute(UUID studentId, UUID sessionId);
}
