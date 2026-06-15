package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.SurahDetailsResult;
import com.quranhifd.backend.quran.domain.values.SurahRank;

public interface GetSurahDetailsUseCase {
    SurahDetailsResult execute(SurahRank surahRank);
}
