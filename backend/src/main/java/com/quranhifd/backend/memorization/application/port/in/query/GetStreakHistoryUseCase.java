package com.quranhifd.backend.memorization.application.port.in.query;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface GetStreakHistoryUseCase {
    List<LocalDate> execute(UUID studentId, LocalDate from, LocalDate to);
}