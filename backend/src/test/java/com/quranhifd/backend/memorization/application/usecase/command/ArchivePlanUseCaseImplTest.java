package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.Mockito.*;

class ArchivePlanUseCaseImplTest {
    private final MemorizationAccessPolicy accessPolicy = mock(MemorizationAccessPolicy.class);
    private final PlanRepository planRepository = mock(PlanRepository.class);
    private final ArchivePlanUseCaseImpl useCase = new ArchivePlanUseCaseImpl(accessPolicy, planRepository);

    @Test
    void archivesOwnedPlan() {
        UUID studentId = UUID.randomUUID();
        UUID planId = UUID.randomUUID();
        Plan plan = mock(Plan.class);

        when(accessPolicy.requireOwnedPlan(new StudentId(studentId), new PlanId(planId))).thenReturn(plan);

        useCase.execute(studentId, planId);

        verify(plan).archive();
        verify(planRepository).save(plan);
    }
}
