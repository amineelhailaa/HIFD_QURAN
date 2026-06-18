package com.quranhifd.backend.memorization.domain.service;

import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.ProgressStatus;
import com.quranhifd.backend.memorization.domain.values.SurahBoundary;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PositionComputer {

    private PositionComputer() {}

    public static AyahRef compute(AyahRef start, Direction direction,
                                   Map<AyahRef, ProgressStatus> states,
                                   List<SurahBoundary> boundaries) {
        AyahRef walker = start;

        while (walker != null) {
            if (!states.containsKey(walker)) {
                return walker;
            }
            walker = nextAyahRef(walker, direction, boundaries);
        }
        return null;
    }

    public static AyahRef nextAyahRef(AyahRef current, Direction direction,
                                       List<SurahBoundary> boundaries) {
        Map<Integer, SurahBoundary> boundaryMap = toMap(boundaries);
        SurahBoundary currentSurah = boundaryMap.get(current.surahRank());

        if (direction == Direction.FRONT_TO_BACK) {
            if (current.ayahRankInSurah() < currentSurah.ayahCount()) {
                return new AyahRef(current.surahRank(), current.ayahRankInSurah() + 1);
            }
            int nextRank = current.surahRank() + 1;
            if (!boundaryMap.containsKey(nextRank)) return null;
            return new AyahRef(nextRank, 1);
        } else {
            if (current.ayahRankInSurah() > 1) {
                return new AyahRef(current.surahRank(), current.ayahRankInSurah() - 1);
            }
            int prevRank = current.surahRank() - 1;
            if (!boundaryMap.containsKey(prevRank)) return null;
            SurahBoundary prevSurah = boundaryMap.get(prevRank);
            return new AyahRef(prevRank, prevSurah.ayahCount());
        }
    }

    private static Map<Integer, SurahBoundary> toMap(List<SurahBoundary> boundaries) {
        Map<Integer, SurahBoundary> map = new HashMap<>();
        for (SurahBoundary b : boundaries) {
            map.put(b.surahRank(), b);
        }
        return map;
    }
}