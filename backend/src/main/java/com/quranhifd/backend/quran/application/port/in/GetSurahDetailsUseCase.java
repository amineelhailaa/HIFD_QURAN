package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.SurahDetailsResult;
import org.springframework.data.domain.Pageable;

public interface GetSurahDetailsUseCase {
    SurahDetailsResult execute(int surahRank, Pageable pageable);
}