package com.quranhifd.backend.memorization.application.port.in.command;

import java.util.UUID;

public interface SaveSurahUseCase {
    void execute(UUID studentId, UUID planId, int surahRank);
}