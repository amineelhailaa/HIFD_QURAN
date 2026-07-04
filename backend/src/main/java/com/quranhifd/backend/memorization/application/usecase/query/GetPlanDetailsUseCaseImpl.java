package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.PlanDetailsResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetPlanDetailsUseCase;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.ProgressStatus;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.util.UUID;

public class GetPlanDetailsUseCaseImpl implements GetPlanDetailsUseCase {

    private final MemorizationAccessPolicy accessPolicy;

    public GetPlanDetailsUseCaseImpl(MemorizationAccessPolicy accessPolicy) {
        this.accessPolicy = accessPolicy;
    }

    @Override
    public PlanDetailsResult execute(UUID studentId, UUID planId) {
        Plan plan = accessPolicy.requireOwnedPlan(new StudentId(studentId), new PlanId(planId));

        int memorized = (int) plan.getAyahStates().values().stream()
                .filter(s -> s == ProgressStatus.MEMORIZED).count();
        int skipped = (int) plan.getAyahStates().values().stream()
                .filter(s -> s == ProgressStatus.SKIPPED).count();

        AyahRef pos = plan.getCurrentPosition();

        return new PlanDetailsResult(
                plan.getId().id(),
                plan.getStatus(),
                plan.getDirection(),
                plan.getReciterId().value(),
                plan.getAyahsPerBlock().value(),
                plan.getBlocksPerSession().value(),
                pos == null ? null : pos.surahRank(),
                pos == null ? null : pos.ayahRankInSurah(),
                memorized,
                skipped,
                plan.getCreatedAt()
        );
    }
}
