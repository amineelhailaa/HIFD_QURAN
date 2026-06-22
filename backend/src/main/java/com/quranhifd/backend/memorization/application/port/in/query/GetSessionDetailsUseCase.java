package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

public interface GetSessionDetailsUseCase {
    SessionResult execute(StudentId studentId, SessionId sessionId);
}
