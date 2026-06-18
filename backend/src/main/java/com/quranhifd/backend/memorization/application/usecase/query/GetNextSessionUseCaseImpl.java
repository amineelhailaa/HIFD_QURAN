package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.BlockResult;
import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetNextSessionUseCase;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.model.Block;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.service.SessionGenerator;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.BlockId;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.SurahBoundary;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@Service
public class GetNextSessionUseCaseImpl implements GetNextSessionUseCase {

    private final PlanRepository planRepository;
    private final SessionRepository sessionRepository;
    private final SessionGenerator sessionGenerator;
    private final QuranReferencePort quranReferencePort;

    public GetNextSessionUseCaseImpl(PlanRepository planRepository,
                                     SessionRepository sessionRepository,
                                     SessionGenerator sessionGenerator,
                                     QuranReferencePort quranReferencePort) {
        this.planRepository = planRepository;
        this.sessionRepository = sessionRepository;
        this.sessionGenerator = sessionGenerator;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    public SessionResult execute(PlanId planId) {
        Optional<Session> active = sessionRepository.findActiveByPlanId(planId);
        if (active.isPresent()) {
            return toResult(active.get());
        }

        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new com.quranhifd.backend.memorization.application.exception.PlanNotFoundException(planId));

        List<SurahBoundaryData> data = quranReferencePort.getAllSurahBoundaries();
        List<SurahBoundary> boundaries = data.stream()
                .map(d -> new SurahBoundary(d.surahRank(), d.ayahCount()))
                .toList();

        SessionId sessionId = new SessionId(UUID.randomUUID());
        Supplier<BlockId> blockIdSupplier = () -> new BlockId(UUID.randomUUID());

        Session session = sessionGenerator.generate(
                plan, boundaries, sessionId, blockIdSupplier, LocalDateTime.now());
        session = sessionRepository.save(session);
        return toResult(session);
    }

    private SessionResult toResult(Session session) {
        List<BlockResult> blockResults = session.getBlocks().stream()
                .map(block -> {
                    List<AyahView> views = quranReferencePort.getAyahsByRefs(block.getAyahRefs());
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
