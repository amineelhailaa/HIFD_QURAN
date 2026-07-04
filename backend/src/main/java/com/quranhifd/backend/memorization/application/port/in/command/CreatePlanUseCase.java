package com.quranhifd.backend.memorization.application.port.in.command;

import com.quranhifd.backend.memorization.application.dto.CreatePlanInput;

import java.util.UUID;

public interface CreatePlanUseCase {
    UUID execute(CreatePlanInput input);
}