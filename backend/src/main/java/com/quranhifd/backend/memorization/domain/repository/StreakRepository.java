package com.quranhifd.backend.memorization.domain.repository;

import com.quranhifd.backend.memorization.domain.model.Streak;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.util.Optional;

public interface StreakRepository {
    Streak save(Streak streak);
    Optional<Streak> findByStudentId(StudentId studentId);
}
