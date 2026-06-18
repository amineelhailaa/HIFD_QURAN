package com.quranhifd.backend.memorization.application.port.in.command;

import com.quranhifd.backend.memorization.application.dto.BlockResult;
import com.quranhifd.backend.memorization.domain.values.BlockId;
import com.quranhifd.backend.memorization.domain.values.BlockPhase;
import com.quranhifd.backend.memorization.domain.values.SessionId;

public interface AdvanceBlockPhaseUseCase {
    BlockResult execute(SessionId sessionId, BlockId blockId, BlockPhase targetPhase);
}
