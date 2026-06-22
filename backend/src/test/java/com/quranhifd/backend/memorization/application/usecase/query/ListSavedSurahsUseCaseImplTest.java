package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.values.AyahsPerBlock;
import com.quranhifd.backend.memorization.domain.values.BlocksPerSession;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.ReciterId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.domain.values.SurahBoundary;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListSavedSurahsUseCaseImplTest {

    private final MemorizationAccessPolicy accessPolicy = mock(MemorizationAccessPolicy.class);
    private final ListSavedSurahsUseCaseImpl useCase = new ListSavedSurahsUseCaseImpl(accessPolicy);

    private static final List<SurahBoundary> BOUNDARIES = List.of(
            new SurahBoundary(1, 7),
            new SurahBoundary(2, 5),
            new SurahBoundary(3, 4),
            new SurahBoundary(4, 6)
    );

    @Test
    void returnsDistinctSortedSavedSurahRanks() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        PlanId planId = new PlanId(UUID.randomUUID());

        Plan plan = Plan.create(planId, studentId, new ReciterId(UUID.randomUUID()),
                Direction.FRONT_TO_BACK, new AyahsPerBlock(5), new BlocksPerSession(3),
                BOUNDARIES, LocalDateTime.now());
        plan.saveSurah(3, refs(3, 4));
        plan.saveSurah(2, refs(2, 5));

        when(accessPolicy.requireOwnedPlan(any(), any())).thenReturn(plan);

        List<Integer> result = useCase.execute(studentId, planId);

        assertEquals(List.of(2, 3), result);
    }

    @Test
    void returnsEmptyWhenNoSavedSurahs() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        PlanId planId = new PlanId(UUID.randomUUID());

        Plan plan = Plan.create(planId, studentId, new ReciterId(UUID.randomUUID()),
                Direction.FRONT_TO_BACK, new AyahsPerBlock(5), new BlocksPerSession(3),
                BOUNDARIES, LocalDateTime.now());

        when(accessPolicy.requireOwnedPlan(any(), any())).thenReturn(plan);

        assertEquals(List.of(), useCase.execute(studentId, planId));
    }

    private static List<com.quranhifd.backend.memorization.domain.values.AyahRef> refs(int surahRank, int count) {
        return java.util.stream.IntStream.rangeClosed(1, count)
                .mapToObj(i -> new com.quranhifd.backend.memorization.domain.values.AyahRef(surahRank, i))
                .toList();
    }
}
