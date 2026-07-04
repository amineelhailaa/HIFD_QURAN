package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.AyahResult;
import org.springframework.data.domain.Page;

public interface SearchAyahsUseCase {
    Page<AyahResult> execute(String query, Integer surahRank, int page, int size);
}
