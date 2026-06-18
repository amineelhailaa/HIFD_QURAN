package com.quranhifd.backend.memorization.domain.service;

import com.quranhifd.backend.memorization.domain.model.Block;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.BlockId;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.SurahBoundary;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class SessionGenerator {

    /**
     * Generate a session for the given plan.
     *
     * @param plan            the plan to generate against
     * @param boundaries      surah boundary metadata
     * @param sessionId       pre-generated session identity (caller-owned)
     * @param blockIdSupplier supplier of block identities (caller-owned)
     * @param createdAt       timestamp for the session (caller-owned)
     * @return a new Session aggregate
     */
    public Session generate(Plan plan, List<SurahBoundary> boundaries,
                            SessionId sessionId, Supplier<BlockId> blockIdSupplier,
                            LocalDateTime createdAt) {
        if (plan.isCompleted()) {
            throw new IllegalStateException("Plan is completed");
        }

        List<Block> blocks = new ArrayList<>();
        int blocksPerSession = plan.getBlocksPerSession().value();
        int ayahsPerBlock = plan.getAyahsPerBlock().value();

        AyahRef walker = plan.getCurrentPosition();
        Map<AyahRef, ?> states = plan.getAyahStates();

        for (int blockIdx = 0; blockIdx < blocksPerSession; blockIdx++) {
            List<AyahRef> blockRefs = collectNextBlock(walker, ayahsPerBlock, states, boundaries, plan.getDirection());
            if (blockRefs.isEmpty()) {
                break;
            }
            blocks.add(new Block(blockIdSupplier.get(), blockRefs, blockIdx));
            AyahRef last = blockRefs.get(blockRefs.size() - 1);
            walker = PositionComputer.nextAyahRef(last, plan.getDirection(), boundaries);
        }

        if (blocks.isEmpty()) {
            throw new IllegalStateException("No more ayahs available for session generation");
        }

        return new Session(
                sessionId,
                plan.getId(),
                blocks,
                plan.getAyahStatesVersion(),
                createdAt
        );
    }

    private List<AyahRef> collectNextBlock(AyahRef start, int count,
                                            Map<AyahRef, ?> states,
                                            List<SurahBoundary> boundaries,
                                            com.quranhifd.backend.memorization.domain.values.Direction direction) {
        List<AyahRef> refs = new ArrayList<>();
        AyahRef walker = start;
        int currentSurah = walker != null ? walker.surahRank() : -1;

        while (walker != null && refs.size() < count) {
            if (states.containsKey(walker)) {
                walker = PositionComputer.nextAyahRef(walker, direction, boundaries);
                if (walker != null) currentSurah = walker.surahRank();
                continue;
            }
            if (walker.surahRank() != currentSurah && currentSurah != -1) {
                break;
            }
            refs.add(walker);
            currentSurah = walker.surahRank();
            walker = PositionComputer.nextAyahRef(walker, direction, boundaries);
        }

        return refs;
    }
}
