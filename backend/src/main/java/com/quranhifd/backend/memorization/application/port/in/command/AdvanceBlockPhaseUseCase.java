package com.quranhifd.backend.memorization.application.port.in.command;

import com.quranhifd.backend.memorization.application.dto.AdvanceBlockPhaseInput;
import com.quranhifd.backend.memorization.application.dto.BlockResult;

public interface AdvanceBlockPhaseUseCase {
    BlockResult execute(AdvanceBlockPhaseInput input);
}
