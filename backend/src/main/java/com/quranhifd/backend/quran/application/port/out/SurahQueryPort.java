package com.quranhifd.backend.quran.application.port.out;

import com.quranhifd.backend.quran.application.port.out.model.AyahProjection;
import com.quranhifd.backend.quran.application.port.out.model.AyahRankProjection;
import com.quranhifd.backend.quran.application.port.out.model.SurahBoundaryProjection;

import java.util.List;

/**
 * Port for querying Quran reference data (surahs and ayahs).
 * Other bounded contexts depend on this port, not on quran JPA internals.
 */
public interface SurahQueryPort {
    List<SurahBoundaryProjection> getAllSurahBoundaries();
    List<AyahProjection> getAyahsBySurahRankAndRanks(int surahRank, List<Integer> ayahRanksInSurah);
    List<AyahRankProjection> getAyahRanksBySurahRank(int surahRank);
}
