package com.quranhifd.backend.memorization.domain.model;

import com.quranhifd.backend.memorization.domain.exception.InvalidPhaseTransitionException;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.BlockId;
import com.quranhifd.backend.memorization.domain.values.BlockPhase;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BlockTest {

    @Test
    void shouldCreateBlockInLearnPhase() {
        Block block = new Block(
                new BlockId(UUID.randomUUID()),
                List.of(new AyahRef(1, 1)),
                0
        );
        assertEquals(BlockPhase.LEARN, block.getPhase());
    }

    @Test
    void shouldAdvanceThroughFullCycle() {
        Block block = new Block(
                new BlockId(UUID.randomUUID()),
                List.of(new AyahRef(1, 1)),
                0
        );

        block.advancePhase(BlockPhase.PRACTICE);
        assertEquals(BlockPhase.PRACTICE, block.getPhase());

        block.advancePhase(BlockPhase.TEST);
        assertEquals(BlockPhase.TEST, block.getPhase());

        block.advancePhase(BlockPhase.COMPLETED);
        assertEquals(BlockPhase.COMPLETED, block.getPhase());
    }

    @Test
    void shouldRejectInvalidTransitionLearnToTest() {
        Block block = new Block(
                new BlockId(UUID.randomUUID()),
                List.of(new AyahRef(1, 1)),
                0
        );
        assertThrows(InvalidPhaseTransitionException.class,
                () -> block.advancePhase(BlockPhase.TEST));
    }

    @Test
    void shouldRejectTransitionFromCompleted() {
        Block block = new Block(
                new BlockId(UUID.randomUUID()),
                List.of(new AyahRef(1, 1)),
                0
        );
        block.advancePhase(BlockPhase.PRACTICE);
        block.advancePhase(BlockPhase.TEST);
        block.advancePhase(BlockPhase.COMPLETED);
        assertThrows(InvalidPhaseTransitionException.class,
                () -> block.advancePhase(BlockPhase.PRACTICE));
    }

    @Test
    void shouldRejectRepeatedTransition() {
        Block block = new Block(
                new BlockId(UUID.randomUUID()),
                List.of(new AyahRef(1, 1)),
                0
        );
        assertThrows(InvalidPhaseTransitionException.class,
                () -> block.advancePhase(BlockPhase.LEARN));
    }

    @Test
    void shouldRejectEmptyAyahRefs() {
        assertThrows(IllegalArgumentException.class,
                () -> new Block(new BlockId(UUID.randomUUID()), List.of(), 0));
    }
}
