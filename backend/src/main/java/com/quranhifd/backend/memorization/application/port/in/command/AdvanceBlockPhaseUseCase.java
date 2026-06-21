package com.quranhifd.backend.memorization.application.port.in.command;

import com.quranhifd.backend.memorization.application.dto.BlockResult;
import com.quranhifd.backend.memorization.domain.values.BlockId;
import com.quranhifd.backend.memorization.domain.values.BlockPhase;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

public interface AdvanceBlockPhaseUseCase {
    BlockResult execute(StudentId studentId, SessionId sessionId, BlockId blockId, BlockPhase targetPhase);
}
