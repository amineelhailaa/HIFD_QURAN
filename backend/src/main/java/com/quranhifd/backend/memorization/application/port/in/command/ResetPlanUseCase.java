package com.quranhifd.backend.memorization.application.port.in.command;

import java.util.UUID;

public interface ResetPlanUseCase {
    void execute(UUID studentId, UUID planId);
}