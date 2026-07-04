package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.ReciterResult;

import java.util.List;

public interface ListRecitersUseCase {
    List<ReciterResult> execute();
}
