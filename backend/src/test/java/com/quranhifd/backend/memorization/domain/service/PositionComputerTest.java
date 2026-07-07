package com.quranhifd.backend.memorization.domain.service;

import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.ProgressStatus;
import com.quranhifd.backend.memorization.domain.values.SurahBoundary;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PositionComputerTest {

    private final List<SurahBoundary> boundaries = List.of(
            new SurahBoundary(1, 7),
            new SurahBoundary(2, 5),
            new SurahBoundary(3, 3)
    );

    @Test
    void shouldStopAtFirstUntouchedAyah() {
        Map<AyahRef, ProgressStatus> states = new HashMap<>();
        states.put(new AyahRef(1, 1), ProgressStatus.MEMORIZED);

        AyahRef result = PositionComputer.compute(
                new AyahRef(1, 1), Direction.FRONT_TO_BACK, states, boundaries
        );
        assertEquals(new AyahRef(1, 2), result);
    }

    @Test
    void shouldSkipMemorizedAndSkipped() {
        Map<AyahRef, ProgressStatus> states = new HashMap<>();
        states.put(new AyahRef(1, 1), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(1, 2), ProgressStatus.SKIPPED);
        states.put(new AyahRef(1, 3), ProgressStatus.MEMORIZED);

        AyahRef result = PositionComputer.compute(
                new AyahRef(1, 1), Direction.FRONT_TO_BACK, states, boundaries
        );
        assertEquals(new AyahRef(1, 4), result);
    }

    @Test
    void shouldReturnNullWhenAllAreKnown() {
        Map<AyahRef, ProgressStatus> states = new HashMap<>();
        for (int i = 1; i <= 7; i++) states.put(new AyahRef(1, i), ProgressStatus.MEMORIZED);
        for (int i = 1; i <= 5; i++) states.put(new AyahRef(2, i), ProgressStatus.MEMORIZED);
        for (int i = 1; i <= 3; i++) states.put(new AyahRef(3, i), ProgressStatus.MEMORIZED);

        AyahRef result = PositionComputer.compute(
                new AyahRef(1, 1), Direction.FRONT_TO_BACK, states, boundaries
        );
        assertNull(result);
    }

    @Test
    void shouldReturnStartWhenEmptyStates() {
        AyahRef result = PositionComputer.compute(
                new AyahRef(1, 1), Direction.FRONT_TO_BACK, new HashMap<>(), boundaries
        );
        assertEquals(new AyahRef(1, 1), result);
    }

    @Test
    void shouldNavigateBackToFrontBySurahAndForwardWithinSurah() {
        Map<AyahRef, ProgressStatus> states = new HashMap<>();
        states.put(new AyahRef(3, 1), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(3, 2), ProgressStatus.MEMORIZED);

        AyahRef result = PositionComputer.compute(
                new AyahRef(3, 1), Direction.BACK_TO_FRONT, states, boundaries
        );
        assertEquals(new AyahRef(3, 3), result);
    }

    @Test
    void shouldCrossSurahBoundaryForward() {
        Map<AyahRef, ProgressStatus> states = new HashMap<>();
        for (int i = 1; i <= 7; i++) states.put(new AyahRef(1, i), ProgressStatus.SKIPPED);

        AyahRef result = PositionComputer.compute(
                new AyahRef(1, 1), Direction.FRONT_TO_BACK, states, boundaries
        );
        assertEquals(new AyahRef(2, 1), result);
    }

    @Test
    void shouldNextAyahRefWithinSurah() {
        AyahRef next = PositionComputer.nextAyahRef(
                new AyahRef(1, 3), Direction.FRONT_TO_BACK, boundaries
        );
        assertEquals(new AyahRef(1, 4), next);
    }

    @Test
    void shouldNextAyahRefCrossSurah() {
        AyahRef next = PositionComputer.nextAyahRef(
                new AyahRef(1, 7), Direction.FRONT_TO_BACK, boundaries
        );
        assertEquals(new AyahRef(2, 1), next);
    }

    @Test
    void shouldNextAyahRefReturnNullAtEnd() {
        AyahRef next = PositionComputer.nextAyahRef(
                new AyahRef(3, 3), Direction.FRONT_TO_BACK, boundaries
        );
        assertNull(next);
    }

    @Test
    void shouldNextAyahRefBackToFrontWithinSurah() {
        AyahRef next = PositionComputer.nextAyahRef(
                new AyahRef(3, 2), Direction.BACK_TO_FRONT, boundaries
        );
        assertEquals(new AyahRef(3, 3), next);
    }

    @Test
    void shouldNextAyahRefBackToFrontCrossSurahAtAyahOne() {
        AyahRef next = PositionComputer.nextAyahRef(
                new AyahRef(3, 3), Direction.BACK_TO_FRONT, boundaries
        );
        assertEquals(new AyahRef(2, 1), next);
    }
}
