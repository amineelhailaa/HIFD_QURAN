package com.quranhifd.backend.memorization.application.port.in.query;

import java.util.List;
import java.util.UUID;

public interface ListSavedSurahsUseCase {
    List<Integer> execute(UUID studentId, UUID planId);
}