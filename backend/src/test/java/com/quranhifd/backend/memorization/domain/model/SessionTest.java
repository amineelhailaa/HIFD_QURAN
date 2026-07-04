package com.quranhifd.backend.memorization.domain.model;

import com.quranhifd.backend.memorization.domain.values.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SessionTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2025, 1, 15, 10, 30);

    @Test
    void shouldCreateSessionInProgress() {
        Session session = createSession();
        assertEquals(SessionStatus.IN_PROGRESS, session.getStatus());
        assertEquals(NOW, session.getCreatedAt());
    }

    @Test
    void shouldFinishWhenAllBlocksCompleted() {
        Session session = createSession();
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.PRACTICE);
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.TEST);
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.COMPLETED);
        session.finish(NOW);
        assertEquals(SessionStatus.FINISHED, session.getStatus());
        assertNotNull(session.getCompletedAt());
    }

    @Test
    void shouldRejectFinishWithIncompleteBlocks() {
        Session session = createSession();
        assertThrows(IllegalStateException.class, () -> session.finish(NOW));
    }

    @Test
    void shouldRejectAdvanceOnFinishedSession() {
        Session session = createSession();
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.PRACTICE);
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.TEST);
        session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.COMPLETED);
        session.finish(NOW);

        assertThrows(IllegalStateException.class,
                () -> session.advanceBlock(session.getBlocks().get(0).getId(), BlockPhase.PRACTICE));
    }

    @Test
    void shouldReturnLastAyahRef() {
        Session session = createSession();
        AyahRef last = session.getLastAyahRef();
        assertEquals(1, last.surahRank());
        assertEquals(3, last.ayahRankInSurah());
    }

    private Session createSession() {
        List<Block> blocks = List.of(
                new Block(new BlockId(UUID.randomUUID()),
                        List.of(new AyahRef(1, 1), new AyahRef(1, 2), new AyahRef(1, 3)),
                        0)
        );
        return new Session(
                new SessionId(UUID.randomUUID()),
                new PlanId(UUID.randomUUID()),
                blocks,
                0L,
                NOW
        );
    }
}
