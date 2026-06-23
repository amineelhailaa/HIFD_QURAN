package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.dto.AdvanceBlockPhaseInput;
import com.quranhifd.backend.memorization.application.dto.BlockResult;
import com.quranhifd.backend.memorization.application.port.in.command.AdvanceBlockPhaseUseCase;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Block;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.*;

import java.util.List;
import java.util.UUID;

public class AdvanceBlockPhaseUseCaseImpl implements AdvanceBlockPhaseUseCase {

    private final MemorizationAccessPolicy accessPolicy;
    private final SessionRepository sessionRepository;
    private final QuranReferencePort quranReferencePort;

    public AdvanceBlockPhaseUseCaseImpl(MemorizationAccessPolicy accessPolicy,
                                        SessionRepository sessionRepository,
                                        QuranReferencePort quranReferencePort) {
        this.accessPolicy = accessPolicy;
        this.sessionRepository = sessionRepository;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    public BlockResult execute(AdvanceBlockPhaseInput input) {
        StudentId sId = new StudentId(input.studentId());
        SessionId sessId = new SessionId(input.sessionId());
        BlockId bId = new BlockId(input.blockId());

        MemorizationAccessPolicy.OwnedSession owned = accessPolicy.requireOwnedSessionWithPlan(sId, sessId);
        Session session = owned.session();
        ReciterId reciterId = owned.plan().getReciterId();

        session.advanceBlock(bId, input.targetPhase());
        session = sessionRepository.save(session);

        Block block = session.getBlocks().stream()
                .filter(b -> b.getId().equals(bId))
                .findFirst()
                .orElseThrow();

        List<AyahView> views = quranReferencePort.getAyahsByRefs(reciterId, block.getAyahRefs());

        return new BlockResult(
                block.getId().id(),
                views,
                block.getPhase(),
                block.getOrder(),
                block.isLast(session.getBlocks().size())
        );
    }
}