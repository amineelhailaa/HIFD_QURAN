package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.util.List;

public interface ListSavedSurahsUseCase {
    List<Integer> execute(StudentId studentId, PlanId planId);
}
