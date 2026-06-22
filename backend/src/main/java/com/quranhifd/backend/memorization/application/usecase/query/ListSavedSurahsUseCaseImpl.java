package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.port.in.query.ListSavedSurahsUseCase;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.ProgressStatus;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ListSavedSurahsUseCaseImpl implements ListSavedSurahsUseCase {

    private final MemorizationAccessPolicy accessPolicy;

    public ListSavedSurahsUseCaseImpl(MemorizationAccessPolicy accessPolicy) {
        this.accessPolicy = accessPolicy;
    }

    @Override
    public List<Integer> execute(StudentId studentId, PlanId planId) {
        Plan plan = accessPolicy.requireOwnedPlan(studentId, planId);

        return plan.getAyahStates().entrySet().stream()
                .filter(e -> e.getValue() == ProgressStatus.SKIPPED)
                .map(Map.Entry::getKey)
                .map(AyahRef::surahRank)
                .distinct()
                .sorted()
                .toList();
    }
}
