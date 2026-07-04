package com.quranhifd.backend.memorization.application.port.in.command;

import java.util.UUID;

public interface ArchivePlanUseCase {
    void execute(UUID studentId, UUID planId);
}