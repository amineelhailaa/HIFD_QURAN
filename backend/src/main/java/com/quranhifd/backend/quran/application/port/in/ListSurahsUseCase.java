package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ListSurahsUseCase {
    Page<SurahSummaryResult> execute(Pageable pageable);
}
