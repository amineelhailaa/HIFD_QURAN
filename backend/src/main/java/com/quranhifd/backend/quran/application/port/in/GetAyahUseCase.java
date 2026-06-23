package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.AyahDetailsResult;

import java.util.UUID;

public interface GetAyahUseCase {
    AyahDetailsResult execute(UUID ayahId);
}