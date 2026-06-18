package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.port.in.command.UnsaveSurahUseCase;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.SurahBoundary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UnsaveSurahUseCaseImpl implements UnsaveSurahUseCase {

    private final PlanRepository planRepository;
    private final SessionRepository sessionRepository;
    private final QuranReferencePort quranReferencePort;

    public UnsaveSurahUseCaseImpl(PlanRepository planRepository,
                                  SessionRepository sessionRepository,
                                  QuranReferencePort quranReferencePort) {
        this.planRepository = planRepository;
        this.sessionRepository = sessionRepository;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    @Transactional
    public void execute(PlanId planId, int surahRank) {
        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new com.quranhifd.backend.memorization.application.exception.PlanNotFoundException(planId));

        List<AyahRef> surahRefs = quranReferencePort.getAyahRefsBySurahRank(surahRank);
        plan.unsaveSurah(surahRank, surahRefs);

        List<SurahBoundaryData> data = quranReferencePort.getAllSurahBoundaries();
        List<SurahBoundary> boundaries = data.stream()
                .map(d -> new SurahBoundary(d.surahRank(), d.ayahCount()))
                .toList();
        plan.recomputePosition(boundaries);

        Optional<Session> active = sessionRepository.findActiveByPlanId(planId);
        active.ifPresent(sessionRepository::delete);

        planRepository.save(plan);
    }
}
