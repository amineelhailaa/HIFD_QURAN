package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetPlanProgressUseCase;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.ProgressStatus;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.stereotype.Service;

@Service
public class GetPlanProgressUseCaseImpl implements GetPlanProgressUseCase {

    private final MemorizationAccessPolicy accessPolicy;
    private final QuranReferencePort quranReferencePort;

    public GetPlanProgressUseCaseImpl(MemorizationAccessPolicy accessPolicy, QuranReferencePort quranReferencePort) {
        this.accessPolicy = accessPolicy;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    public PlanProgressResult execute(StudentId studentId, PlanId planId) {
        Plan plan = accessPolicy.requireOwnedPlan(studentId, planId);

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
