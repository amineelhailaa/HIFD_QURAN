package com.quranhifd.backend.memorization.application.port.in.command;

import com.quranhifd.backend.memorization.domain.values.PlanId;

public interface UnsaveSurahUseCase {
    void execute(PlanId planId, int surahRank);
}
