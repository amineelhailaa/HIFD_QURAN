package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.port.in.command.ResetPlanUseCase;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.domain.values.SurahBoundary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ResetPlanUseCaseImpl implements ResetPlanUseCase {

    private final MemorizationAccessPolicy accessPolicy;
    private final PlanRepository planRepository;
    private final SessionRepository sessionRepository;
    private final QuranReferencePort quranReferencePort;

    public ResetPlanUseCaseImpl(MemorizationAccessPolicy accessPolicy,
                                PlanRepository planRepository,
                                SessionRepository sessionRepository,
                                QuranReferencePort quranReferencePort) {
        this.accessPolicy = accessPolicy;
        this.planRepository = planRepository;
        this.sessionRepository = sessionRepository;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    @Transactional
    public void execute(StudentId studentId, PlanId planId) {
        Plan plan = accessPolicy.requireOwnedPlan(studentId, planId);

        List<SurahBoundaryData> data = quranReferencePort.getAllSurahBoundaries();
        List<SurahBoundary> boundaries = data.stream()
                .map(d -> new SurahBoundary(d.surahRank(), d.ayahCount()))
                .toList();

        plan.reset(boundaries);

        Optional<Session> active = sessionRepository.findActiveByPlanId(planId);
        active.ifPresent(sessionRepository::delete);

        planRepository.save(plan);
    }
}
