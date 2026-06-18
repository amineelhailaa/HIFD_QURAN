package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetPlanProgressUseCase;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.ProgressStatus;
import org.springframework.stereotype.Service;

@Service
public class GetPlanProgressUseCaseImpl implements GetPlanProgressUseCase {

    private final PlanRepository planRepository;
    private final QuranReferencePort quranReferencePort;

    public GetPlanProgressUseCaseImpl(PlanRepository planRepository, QuranReferencePort quranReferencePort) {
        this.planRepository = planRepository;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    public PlanProgressResult execute(PlanId planId) {
        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new com.quranhifd.backend.memorization.application.exception.PlanNotFoundException(planId));

        int memorized = (int) plan.getAyahStates().values().stream()
                .filter(s -> s == ProgressStatus.MEMORIZED).count();
        int skipped = (int) plan.getAyahStates().values().stream()
                .filter(s -> s == ProgressStatus.SKIPPED).count();

        int totalAyahs = quranReferencePort.getAllSurahBoundaries().stream()
                .mapToInt(SurahBoundaryData::ayahCount).sum();
        int known = memorized + skipped;
        double pct = totalAyahs > 0 ? (known * 100.0 / totalAyahs) : 0.0;

        return new PlanProgressResult(
                plan.getId().id(),
                plan.getStatus(),
                memorized,
                skipped,
                plan.isCompleted() ? null : plan.getCurrentPosition().surahRank(),
                plan.isCompleted() ? null : plan.getCurrentPosition().ayahRankInSurah(),
                totalAyahs - known,
                pct
        );
    }
}
