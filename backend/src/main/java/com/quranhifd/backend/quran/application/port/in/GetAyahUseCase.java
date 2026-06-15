package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.AyahDetailsResult;
import com.quranhifd.backend.quran.domain.values.AyahId;

public interface GetAyahUseCase {
    AyahDetailsResult execute(AyahId ayahId);
}
