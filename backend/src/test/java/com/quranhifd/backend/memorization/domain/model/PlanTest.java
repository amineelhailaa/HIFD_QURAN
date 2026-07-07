package com.quranhifd.backend.memorization.domain.model;

import com.quranhifd.backend.memorization.domain.exception.PlanResetRejectedException;
import com.quranhifd.backend.memorization.domain.exception.PlanSettingsUpdateRejectedException;
import com.quranhifd.backend.memorization.domain.exception.SaveRejectedException;
import com.quranhifd.backend.memorization.domain.exception.SessionStaleException;
import com.quranhifd.backend.memorization.domain.exception.UnsaveRejectedException;
import com.quranhifd.backend.memorization.domain.values.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PlanTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2025, 1, 1, 12, 0);

    private List<SurahBoundary> boundaries;

    @BeforeEach
    void setUp() {
        boundaries = List.of(
                new SurahBoundary(1, 7),
                new SurahBoundary(2, 5),
                new SurahBoundary(3, 3)
        );
    }

    @Test
    void shouldCreatePlanWithCorrectInitialPosition() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);
        assertEquals(new AyahRef(1, 1), plan.getCurrentPosition());
        assertEquals(PlanStatus.IN_PROGRESS, plan.getStatus());
        assertEquals(NOW, plan.getCreatedAt());
        assertEquals(0L, plan.getAyahStatesVersion());
    }

    @Test
    void shouldCreateBackToFrontPlanAtFirstAyahOfLastSurah() {
        Plan plan = createEmptyPlan(Direction.BACK_TO_FRONT);
        assertEquals(new AyahRef(3, 1), plan.getCurrentPosition());
        assertEquals(PlanStatus.IN_PROGRESS, plan.getStatus());
    }

    @Test
    void shouldSaveSurahAsSkipped() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);
        List<AyahRef> surahRefs = List.of(new AyahRef(2, 1), new AyahRef(2, 2));

        plan.saveSurah(2, surahRefs);
        assertEquals(ProgressStatus.SKIPPED, plan.getAyahStates().get(new AyahRef(2, 1)));
        assertEquals(1L, plan.getAyahStatesVersion());
    }

    @Test
    void shouldRejectSaveWhenMemorized() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);
        List<AyahRef> surahRefs = List.of(new AyahRef(1, 1), new AyahRef(1, 2));

        // Set ayahs 1:1-1:2 as MEMORIZED via a completed session
        Session s = makeCompletedSession(plan, 1, 1, 2);
        plan.completeSession(s, boundaries, LocalDateTime.of(2025, 1, 1, 12, 0));

        assertThrows(SaveRejectedException.class,
                () -> plan.saveSurah(1, surahRefs));
    }

    @Test
    void shouldUnsaveSkippedSurah() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);
        List<AyahRef> surahRefs = List.of(new AyahRef(2, 1), new AyahRef(2, 2));

        plan.saveSurah(2, surahRefs);
        assertEquals(ProgressStatus.SKIPPED, plan.getAyahStates().get(new AyahRef(2, 1)));

        plan.unsaveSurah(2, surahRefs);
        assertNull(plan.getAyahStates().get(new AyahRef(2, 1)));
    }

    @Test
    void shouldRejectUnsaveWhenMemorized() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);
        List<AyahRef> surahRefs = List.of(new AyahRef(1, 1), new AyahRef(1, 2));

        Session s2 = makeCompletedSession(plan, 1, 1, 2);
        plan.completeSession(s2, boundaries, LocalDateTime.of(2025, 1, 1, 12, 0));

        assertThrows(UnsaveRejectedException.class,
                () -> plan.unsaveSurah(1, surahRefs));
    }

    @Test
    void shouldCompleteSessionAndSetMemorized() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);

        Session session = new Session(
                new SessionId(UUID.randomUUID()),
                plan.getId(),
                List.of(new Block(new BlockId(UUID.randomUUID()),
                        List.of(new AyahRef(1, 1), new AyahRef(1, 2), new AyahRef(1, 3)),
                        0)),
                plan.getAyahStatesVersion(),
                LocalDateTime.of(2025, 1, 1, 12, 0)
        );
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.PRACTICE);
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.TEST);
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.COMPLETED);

        plan.completeSession(session, boundaries, LocalDateTime.of(2025, 1, 1, 12, 0));

        assertEquals(ProgressStatus.MEMORIZED, plan.getAyahStates().get(new AyahRef(1, 1)));
        assertEquals(ProgressStatus.MEMORIZED, plan.getAyahStates().get(new AyahRef(1, 2)));
        assertEquals(ProgressStatus.MEMORIZED, plan.getAyahStates().get(new AyahRef(1, 3)));
        assertEquals(new AyahRef(1, 4), plan.getCurrentPosition());
        assertEquals(SessionStatus.FINISHED, session.getStatus());
    }

    @Test
    void shouldCompleteBackToFrontSessionForwardWithinSurahThenPreviousSurah() {
        Plan plan = createEmptyPlan(Direction.BACK_TO_FRONT);

        Session session = new Session(
                new SessionId(UUID.randomUUID()),
                plan.getId(),
                List.of(
                        new Block(new BlockId(UUID.randomUUID()),
                                List.of(new AyahRef(3, 1), new AyahRef(3, 2), new AyahRef(3, 3)),
                                0),
                        new Block(new BlockId(UUID.randomUUID()),
                                List.of(new AyahRef(2, 1), new AyahRef(2, 2)),
                                1)
                ),
                plan.getAyahStatesVersion(),
                LocalDateTime.of(2025, 1, 1, 12, 0)
        );
        for (Block block : session.getBlocks()) {
            session.advanceBlock(block.getId(), BlockPhase.PRACTICE);
            session.advanceBlock(block.getId(), BlockPhase.TEST);
            session.advanceBlock(block.getId(), BlockPhase.COMPLETED);
        }

        plan.completeSession(session, boundaries, LocalDateTime.of(2025, 1, 1, 12, 0));

        assertEquals(ProgressStatus.MEMORIZED, plan.getAyahStates().get(new AyahRef(3, 1)));
        assertEquals(ProgressStatus.MEMORIZED, plan.getAyahStates().get(new AyahRef(3, 2)));
        assertEquals(ProgressStatus.MEMORIZED, plan.getAyahStates().get(new AyahRef(3, 3)));
        assertEquals(ProgressStatus.MEMORIZED, plan.getAyahStates().get(new AyahRef(2, 1)));
        assertEquals(ProgressStatus.MEMORIZED, plan.getAyahStates().get(new AyahRef(2, 2)));
        assertEquals(new AyahRef(2, 3), plan.getCurrentPosition());
    }

    @Test
    void shouldCompleteSessionAndOverrideSkipped() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);
        plan.saveSurah(1, List.of(new AyahRef(1, 1), new AyahRef(1, 2)));

        Session session = new Session(
                new SessionId(UUID.randomUUID()),
                plan.getId(),
                List.of(new Block(new BlockId(UUID.randomUUID()),
                        List.of(new AyahRef(1, 1), new AyahRef(1, 2)), 0)),
                plan.getAyahStatesVersion(),
                LocalDateTime.of(2025, 1, 1, 12, 0)
        );
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.PRACTICE);
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.TEST);
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.COMPLETED);

        plan.completeSession(session, boundaries, LocalDateTime.of(2025, 1, 1, 12, 0));

        assertEquals(ProgressStatus.MEMORIZED, plan.getAyahStates().get(new AyahRef(1, 1)));
        assertEquals(ProgressStatus.MEMORIZED, plan.getAyahStates().get(new AyahRef(1, 2)));
    }

    @Test
    void shouldRejectStaleSession() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);
        plan.saveSurah(2, List.of(new AyahRef(2, 1))); // bumps version to 1

        Session session = new Session(
                new SessionId(UUID.randomUUID()),
                plan.getId(),
                List.of(new Block(new BlockId(UUID.randomUUID()),
                        List.of(new AyahRef(1, 1), new AyahRef(1, 2)), 0)),
                0L, // stale: plan is now at version 1
                LocalDateTime.of(2025, 1, 1, 12, 0)
        );
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.PRACTICE);
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.TEST);
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.COMPLETED);

        assertThrows(SessionStaleException.class,
                () -> plan.completeSession(session, boundaries, LocalDateTime.of(2025, 1, 1, 12, 0)));
    }

    @Test
    void shouldIncrementVersionOnMutation() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);
        assertEquals(0L, plan.getAyahStatesVersion());

        plan.saveSurah(2, List.of(new AyahRef(2, 1)));
        assertEquals(1L, plan.getAyahStatesVersion());

        Session s3 = makeCompletedSession(plan, 1, 1, 5);
        plan.completeSession(s3, boundaries, LocalDateTime.of(2025, 1, 1, 12, 0));
        assertEquals(2L, plan.getAyahStatesVersion());
    }

    @Test
    void shouldRejectNullPositionOnReconstitute() {
        assertThrows(NullPointerException.class, () ->
                Plan.reconstitute(
                        new PlanId(UUID.randomUUID()),
                        new StudentId(UUID.randomUUID()),
                        new ReciterId(UUID.randomUUID()),
                        Direction.FRONT_TO_BACK,
                        new AyahsPerBlock(3),
                        new BlocksPerSession(2),
                        null, // null position should fail for in-progress plans
                        PlanStatus.IN_PROGRESS,
                        new HashMap<>(),
                        0L,
                        NOW
                ));
    }

    @Test
    void shouldMarkPlanCompletedWhenNoCurrentPositionRemains() {
        Map<AyahRef, ProgressStatus> states = new HashMap<>();
        states.put(new AyahRef(1, 1), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(1, 2), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(1, 3), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(1, 4), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(1, 5), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(1, 6), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(1, 7), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(2, 1), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(2, 2), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(2, 3), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(2, 4), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(2, 5), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(3, 1), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(3, 2), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(3, 3), ProgressStatus.MEMORIZED);

        Plan plan = Plan.reconstitute(
                new PlanId(UUID.randomUUID()),
                new StudentId(UUID.randomUUID()),
                new ReciterId(UUID.randomUUID()),
                Direction.FRONT_TO_BACK,
                new AyahsPerBlock(3),
                new BlocksPerSession(2),
                new AyahRef(3, 3),
                PlanStatus.IN_PROGRESS,
                states,
                0L,
                NOW
        );

        plan.recomputePosition(boundaries);

        assertEquals(PlanStatus.COMPLETED, plan.getStatus());
        assertTrue(plan.isCompleted());
        assertNull(plan.getCurrentPosition());
    }

    @Test
    void shouldResetPlanClearingAllStatesAndPosition() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);
        plan.saveSurah(2, List.of(new AyahRef(2, 1), new AyahRef(2, 2))); // SKIPPED
        Session s = makeCompletedSession(plan, 1, 1, 3); // MEMORIZED 1:1-1:3
        plan.completeSession(s, boundaries, NOW);
        long versionBeforeReset = plan.getAyahStatesVersion();

        plan.reset(boundaries);

        assertTrue(plan.getAyahStates().isEmpty());
        assertEquals(new AyahRef(1, 1), plan.getCurrentPosition());
        assertEquals(PlanStatus.IN_PROGRESS, plan.getStatus());
        assertEquals(versionBeforeReset + 1, plan.getAyahStatesVersion());
    }

    @Test
    void shouldRejectResetOfCompletedPlan() {
        Map<AyahRef, ProgressStatus> states = new HashMap<>();
        states.put(new AyahRef(1, 1), ProgressStatus.MEMORIZED);
        Plan plan = Plan.reconstitute(
                new PlanId(UUID.randomUUID()),
                new StudentId(UUID.randomUUID()),
                new ReciterId(UUID.randomUUID()),
                Direction.FRONT_TO_BACK,
                new AyahsPerBlock(3),
                new BlocksPerSession(2),
                null,
                PlanStatus.COMPLETED,
                states,
                0L,
                NOW
        );

        assertThrows(PlanResetRejectedException.class, () -> plan.reset(boundaries));
    }

    @Test
    void shouldUpdateOnlyEditableSettings() {
        Plan plan = createEmptyPlan(Direction.FRONT_TO_BACK);
        UUID newReciterId = UUID.randomUUID();
        AyahRef positionBefore = plan.getCurrentPosition();
        long versionBefore = plan.getAyahStatesVersion();

        plan.updateSettings(
                new ReciterId(newReciterId),
                new AyahsPerBlock(6),
                new BlocksPerSession(4)
        );

        assertEquals(newReciterId, plan.getReciterId().value());
        assertEquals(6, plan.getAyahsPerBlock().value());
        assertEquals(4, plan.getBlocksPerSession().value());
        assertEquals(Direction.FRONT_TO_BACK, plan.getDirection());
        assertEquals(positionBefore, plan.getCurrentPosition());
        assertEquals(versionBefore, plan.getAyahStatesVersion());
    }

    @Test
    void shouldRejectSettingsUpdateOfCompletedPlan() {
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

        assertThrows(PlanSettingsUpdateRejectedException.class, () ->
                plan.updateSettings(new ReciterId(UUID.randomUUID()), new AyahsPerBlock(4), new BlocksPerSession(2)));
    }

    /**
     * Build a fully completed session covering ayahs [surahRank:from] through [surahRank:to].
     */
    private Session makeCompletedSession(Plan plan, int surahRank, int fromAyah, int toAyah) {
        List<AyahRef> refs = new java.util.ArrayList<>();
        for (int i = fromAyah; i <= toAyah; i++) {
            refs.add(new AyahRef(surahRank, i));
        }
        Session session = new Session(
                new SessionId(UUID.randomUUID()),
                plan.getId(),
                List.of(new Block(new BlockId(UUID.randomUUID()), refs, 0)),
                plan.getAyahStatesVersion(),
                LocalDateTime.of(2025, 1, 1, 12, 0)
        );
        // advance the single block through full lifecycle
        BlockId bid = session.getBlocks().get(0).getId();
        session.advanceBlock(bid, BlockPhase.PRACTICE);
        session.advanceBlock(bid, BlockPhase.TEST);
        session.advanceBlock(bid, BlockPhase.COMPLETED);
        return session;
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
}
