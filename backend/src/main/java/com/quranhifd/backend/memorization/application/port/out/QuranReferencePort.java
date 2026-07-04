package com.quranhifd.backend.memorization.application.port.out;

import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.ReciterId;

import java.util.List;
import java.util.UUID;

public interface QuranReferencePort {
    List<SurahBoundaryData> getAllSurahBoundaries();
    List<AyahView> getAyahsByRefs(ReciterId reciterId, List<AyahRef> refs);
    List<AyahRef> getAyahRefsBySurahRank(int surahRank);
    boolean reciterExists(UUID reciterId);
}
