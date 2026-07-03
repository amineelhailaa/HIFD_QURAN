package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.dto.PlanDetailsResult;
import com.quranhifd.backend.memorization.application.dto.UpdatePlanSettingsInput;
import com.quranhifd.backend.memorization.application.exception.ReciterNotFoundException;
import com.quranhifd.backend.memorization.application.port.in.command.UpdatePlanSettingsUseCase;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.values.*;

public class UpdatePlanSettingsUseCaseImpl implements UpdatePlanSettingsUseCase {

    private final MemorizationAccessPolicy accessPolicy;
    private final PlanRepository planRepository;
    private final QuranReferencePort quranReferencePort;

    public UpdatePlanSettingsUseCaseImpl(MemorizationAccessPolicy accessPolicy,
                                         PlanRepository planRepository,
                                         QuranReferencePort quranReferencePort) {
        this.accessPolicy = accessPolicy;
        this.planRepository = planRepository;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    public PlanDetailsResult execute(UpdatePlanSettingsInput input) {
        if (!quranReferencePort.reciterExists(input.reciterId())) {
            throw new ReciterNotFoundException(input.reciterId());
        }

        Plan plan = accessPolicy.requireOwnedPlan(
                new StudentId(input.studentId()),
                new PlanId(input.planId())
        );

        plan.updateSettings(
                new ReciterId(input.reciterId()),
                new AyahsPerBlock(input.ayahsPerBlock()),
                new BlocksPerSession(input.blocksPerSession())
        );

        plan = planRepository.save(plan);
        return toDetails(plan);
    }

    private PlanDetailsResult toDetails(Plan plan) {
        AyahRef position = plan.getCurrentPosition();
        int memorized = (int) plan.getAyahStates().values().stream()
                .filter(status -> status == ProgressStatus.MEMORIZED)
                .count();
        int skipped = (int) plan.getAyahStates().values().stream()
                .filter(status -> status == ProgressStatus.SKIPPED)
                .count();

        return new PlanDetailsResult(
                plan.getId().id(),
                plan.getStatus(),
                plan.getDirection(),
                plan.getReciterId().value(),
                plan.getAyahsPerBlock().value(),
                plan.getBlocksPerSession().value(),
                position == null ? null : position.surahRank(),
                position == null ? null : position.ayahRankInSurah(),
                memorized,
                skipped,
                plan.getCreatedAt()
        );
    }
}
