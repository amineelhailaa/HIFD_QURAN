package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.dto.BlockResult;
import com.quranhifd.backend.memorization.application.port.in.command.AdvanceBlockPhaseUseCase;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.domain.model.Block;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.BlockId;
import com.quranhifd.backend.memorization.domain.values.BlockPhase;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdvanceBlockPhaseUseCaseImpl implements AdvanceBlockPhaseUseCase {

    private final SessionRepository sessionRepository;
    private final QuranReferencePort quranReferencePort;

    public AdvanceBlockPhaseUseCaseImpl(SessionRepository sessionRepository, QuranReferencePort quranReferencePort) {
        this.sessionRepository = sessionRepository;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    public BlockResult execute(SessionId sessionId, BlockId blockId, BlockPhase targetPhase) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId.id()));

        session.advanceBlock(blockId, targetPhase);
        session = sessionRepository.save(session);

        Block block = session.getBlocks().stream()
                .filter(b -> b.getId().equals(blockId))
                .findFirst()
                .orElseThrow();

        List<AyahView> views = quranReferencePort.getAyahsByRefs(block.getAyahRefs());

        return new BlockResult(
                block.getId().id(),
                views,
                block.getPhase(),
                block.getOrder(),
                block.isLast(session.getBlocks().size())
        );
    }
}
