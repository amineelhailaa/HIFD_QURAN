package com.quranhifd.backend.memorization.application.port.in.command;

import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;

public interface UnsaveSurahUseCase {
    void execute(StudentId studentId, PlanId planId, int surahRank);
}
