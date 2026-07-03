package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.application.port.in.query.ListStudentPlansUseCase;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.util.List;
import java.util.UUID;

public class ListStudentPlansUseCaseImpl implements ListStudentPlansUseCase {

    private final PlanRepository planRepository;

    public ListStudentPlansUseCaseImpl(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Override
    public List<PlanSummaryResult> execute(UUID studentId) {
        return planRepository.findAllByStudentId(new StudentId(studentId)).stream()
                .map(ListStudentPlansUseCaseImpl::toSummary)
                .toList();
    }

    static PlanSummaryResult toSummary(Plan plan) {
        AyahRef pos = plan.getCurrentPosition();
        return new PlanSummaryResult(
                plan.getId().id(),
                plan.getStatus(),
                plan.getDirection(),
                plan.getReciterId().value(),
                plan.getAyahsPerBlock().value(),
                plan.getBlocksPerSession().value(),
                pos == null ? null : pos.surahRank(),
                pos == null ? null : pos.ayahRankInSurah(),
                plan.getCreatedAt()
        );
    }
}
