package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.SessionResult;

import java.util.Optional;
import java.util.UUID;

public interface GetLastCompletedSessionUseCase {
    Optional<SessionResult> execute(UUID studentId, UUID planId);
}
