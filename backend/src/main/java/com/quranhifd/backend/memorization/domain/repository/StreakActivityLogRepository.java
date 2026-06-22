package com.quranhifd.backend.memorization.domain.repository;

import com.quranhifd.backend.memorization.domain.values.StudentId;
import java.time.LocalDate;
import java.util.List;

public interface StreakActivityLogRepository {
    void recordActivity(StudentId studentId, LocalDate date);
    List<LocalDate> findActivityDates(StudentId studentId, LocalDate from, LocalDate to);
}
