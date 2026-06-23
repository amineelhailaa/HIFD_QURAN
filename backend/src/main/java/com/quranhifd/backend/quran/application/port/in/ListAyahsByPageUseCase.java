package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.AyahResult;

import java.util.List;

public interface ListAyahsByPageUseCase {
    List<AyahResult> execute(int pageNumber);
}