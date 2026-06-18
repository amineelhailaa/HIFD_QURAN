package com.quranhifd.backend.memorization.domain.repository;

import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.util.Optional;

public interface PlanRepository {
    Plan save(Plan plan);
    Optional<Plan> findById(PlanId id);
    Optional<Plan> findByStudentId(StudentId studentId);
}
