package com.quranhifd.backend.memorization.application.service;

import com.quranhifd.backend.memorization.application.dto.BlockResult;
import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.values.ReciterId;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Builds the application-level {@link SessionResult} view from a {@link Session}
 * aggregate, resolving each block's ayah content/audio through the plan's reciter.
 * Shared by the next/active/details session query use cases.
 */
@Service
public class SessionResultAssembler {

    private final QuranReferencePort quranReferencePort;

    public SessionResultAssembler(QuranReferencePort quranReferencePort) {
        this.quranReferencePort = quranReferencePort;
    }

    public SessionResult toResult(Session session, ReciterId reciterId) {
        List<BlockResult> blockResults = session.getBlocks().stream()
                .map(block -> {
                    List<AyahView> views = quranReferencePort.getAyahsByRefs(reciterId, block.getAyahRefs());
                    return new BlockResult(
                            block.getId().id(),
                            views,
                            block.getPhase(),
                            block.getOrder(),
                            block.isLast(session.getBlocks().size())
                    );
                })
                .toList();

        return new SessionResult(
                session.getId().id(),
                session.getPlanId().id(),
                session.getStatus(),
                blockResults
        );
    }
}
