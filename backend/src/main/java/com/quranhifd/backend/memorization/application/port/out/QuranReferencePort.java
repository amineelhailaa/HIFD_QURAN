package com.quranhifd.backend.memorization.application.port.out;

import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.values.AyahRef;

import java.util.List;

public interface QuranReferencePort {
    List<SurahBoundaryData> getAllSurahBoundaries();
    List<AyahView> getAyahsByRefs(List<AyahRef> refs);
    List<AyahRef> getAyahRefsBySurahRank(int surahRank);
}
