package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;

import java.util.List;

public interface ListSurahsUseCase {
    List<SurahSummaryResult> execute();
}
