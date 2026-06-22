package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.domain.values.StudentId;
import java.time.LocalDate;
import java.util.List;

public interface GetStreakHistoryUseCase {
    List<LocalDate> execute(StudentId studentId, LocalDate from, LocalDate to);
}
