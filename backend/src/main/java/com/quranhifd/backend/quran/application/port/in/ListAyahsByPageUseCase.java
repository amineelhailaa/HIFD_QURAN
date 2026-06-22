package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.AyahResult;
import com.quranhifd.backend.quran.domain.values.PageNumber;

import java.util.List;

public interface ListAyahsByPageUseCase {
    List<AyahResult> execute(PageNumber pageNumber);
}
