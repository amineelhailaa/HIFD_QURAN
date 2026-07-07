package com.quranhifd.backend.memorization.domain.service;

import com.quranhifd.backend.memorization.domain.model.Block;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.values.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SessionGeneratorTest {

    private final List<SurahBoundary> boundaries = List.of(
            new SurahBoundary(1, 7),
            new SurahBoundary(2, 5),
            new SurahBoundary(3, 3)
    );

    private static final LocalDateTime NOW = LocalDateTime.of(2025, 1, 1, 12, 0);

    private final SessionGenerator generator = new SessionGenerator();

    private final SessionId sessionId = new SessionId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
    private final Supplier<BlockId> blockIdSupplier = new Supplier<>() {
        private int counter = 0;
        @Override
        public BlockId get() {
            return new BlockId(UUID.fromString(
                    String.format("22222222-2222-2222-2222-%012d", counter++)));
        }
    };

    @Test
    void shouldGenerateSessionWithCorrectBlocks() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);
        Session session = generate(plan);

        assertEquals(2, session.getBlocks().size());
        assertEquals(3, session.getBlocks().get(0).getAyahRefs().size());
        assertEquals(3, session.getBlocks().get(1).getAyahRefs().size());
        assertEquals(BlockPhase.LEARN, session.getBlocks().get(0).getPhase());
        assertEquals(new AyahRef(1, 1), session.getBlocks().get(0).getAyahRefs().get(0));
    }

    @Test
    void shouldSkipMemorizedAndSkipped() {
        Map<AyahRef, ProgressStatus> states = new HashMap<>();
        states.put(new AyahRef(1, 1), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(1, 2), ProgressStatus.SKIPPED);

        Plan plan = createPlanWithStates(Direction.FRONT_TO_BACK, states);

        Session session = generate(plan);
        assertEquals(new AyahRef(1, 3), session.getBlocks().get(0).getAyahRefs().get(0));
    }

    @Test
    void shouldRespectSurahBoundary() {
        Map<AyahRef, ProgressStatus> states = new HashMap<>();
        for (int i = 1; i <= 7; i++) states.put(new AyahRef(1, i), ProgressStatus.MEMORIZED);

        Plan plan = createPlanWithStates(Direction.FRONT_TO_BACK, states);

        Session session = generate(plan);
        assertEquals(new AyahRef(2, 1), session.getBlocks().get(0).getAyahRefs().get(0));
    }

    @Test
    void shouldRespectSurahBoundaryMidBlock() {
        Map<AyahRef, ProgressStatus> states = new HashMap<>();
        for (int i = 1; i <= 5; i++) states.put(new AyahRef(1, i), ProgressStatus.MEMORIZED);

        Plan plan = createPlanWithStates(Direction.FRONT_TO_BACK, states);

        Session session = generate(plan);
        Block firstBlock = session.getBlocks().get(0);
        assertEquals(2, firstBlock.getAyahRefs().size());
        assertEquals(new AyahRef(1, 6), firstBlock.getAyahRefs().get(0));
        assertEquals(new AyahRef(1, 7), firstBlock.getAyahRefs().get(1));
    }

    @Test
    void shouldGenerateBackToFrontBySurahAndForwardWithinSurah() {
        Plan plan = createEmptyPlan(Direction.BACK_TO_FRONT);
        Session session = generate(plan);

        assertEquals(new AyahRef(3, 1), session.getBlocks().get(0).getAyahRefs().get(0));
        assertEquals(new AyahRef(3, 3), session.getBlocks().get(0).getAyahRefs().get(2));
        assertEquals(new AyahRef(2, 1), session.getBlocks().get(1).getAyahRefs().get(0));
    }

    @Test
    void shouldCaptureCorrectVersion() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);
        Session session = generate(plan);
        assertEquals(0L, session.getPlanAyahStatesVersion());
        assertEquals(NOW, session.getCreatedAt());
        assertEquals(sessionId, session.getId());
    }

    @Test
    void shouldThrowWhenNoMoreAyahs() {
        Map<AyahRef, ProgressStatus> states = new HashMap<>();
        for (int i = 1; i <= 7; i++) states.put(new AyahRef(1, i), ProgressStatus.MEMORIZED);
        for (int i = 1; i <= 5; i++) states.put(new AyahRef(2, i), ProgressStatus.MEMORIZED);
        for (int i = 1; i <= 3; i++) states.put(new AyahRef(3, i), ProgressStatus.MEMORIZED);

        Plan plan = createPlanWithStates(Direction.FRONT_TO_BACK, states);

        assertThrows(IllegalStateException.class, () -> generate(plan));
    }

    @Test
    void shouldRejectCompletedPlan() {
        Plan plan = Plan.reconstitute(
                new PlanId(UUID.randomUUID()),
                new StudentId(UUID.randomUUID()),
                new ReciterId(UUID.randomUUID()),
                Direction.FRONT_TO_BACK,
                new AyahsPerBlock(3),
                new BlocksPerSession(2),
                null,
                PlanStatus.COMPLETED,
                new HashMap<>(),
                0L,
                NOW
        );

        assertThrows(IllegalStateException.class, () -> generate(plan));
    }

    private Session generate(Plan plan) {
        return generator.generate(plan, boundaries, sessionId, blockIdSupplier, NOW);
    }

    private Plan createEmptyPlan(Direction direction) {
        return Plan.create(
                new PlanId(UUID.randomUUID()),
                new StudentId(UUID.randomUUID()),
                new ReciterId(UUID.randomUUID()),
                direction,
                new AyahsPerBlock(3),
                new BlocksPerSession(2),
                boundaries,
                NOW
        );
    }

    private Plan createPlanWithStates(Direction direction, Map<AyahRef, ProgressStatus> states) {
        AyahRef startPos = direction == Direction.FRONT_TO_BACK
                ? new AyahRef(1, 1)
                : new AyahRef(3, 1);
        return Plan.reconstitute(
                new PlanId(UUID.randomUUID()),
                new StudentId(UUID.randomUUID()),
                new ReciterId(UUID.randomUUID()),
                direction,
                new AyahsPerBlock(3),
                new BlocksPerSession(2),
                startPos,
                PlanStatus.IN_PROGRESS,
                new HashMap<>(states),
                0L,
                NOW
        );
    }
}
