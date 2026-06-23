package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.StreakResult;

import java.util.UUID;

public interface GetStudentStreakUseCase {
    StreakResult execute(UUID studentId);
}