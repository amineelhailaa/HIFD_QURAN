package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.dto.UpdatePlanSettingsInput;
import com.quranhifd.backend.memorization.application.exception.ReciterNotFoundException;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.values.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UpdatePlanSettingsUseCaseImplTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2025, 1, 1, 12, 0);

    private final PlanRepository planRepository = mock(PlanRepository.class);
    private final SessionRepository sessionRepository = mock(SessionRepository.class);
    private final QuranReferencePort quranReferencePort = mock(QuranReferencePort.class);
    private final MemorizationAccessPolicy accessPolicy = new MemorizationAccessPolicy(planRepository, sessionRepository);
    private final UpdatePlanSettingsUseCaseImpl useCase = new UpdatePlanSettingsUseCaseImpl(
            accessPolicy, planRepository, quranReferencePort);

    @Test
    void rejectsUnknownReciter() {
        UUID reciterId = UUID.randomUUID();
        UpdatePlanSettingsInput input = input(UUID.randomUUID(), UUID.randomUUID(), reciterId);
        when(quranReferencePort.reciterExists(reciterId)).thenReturn(false);

        assertThrows(ReciterNotFoundException.class, () -> useCase.execute(input));

        verify(planRepository, never()).save(any());
    }

    @Test
    void updatesOwnedPlanSettings() {
        UUID studentId = UUID.randomUUID();
        UUID planId = UUID.randomUUID();
        UUID reciterId = UUID.randomUUID();
        Plan plan = createPlan(studentId, planId);
        when(quranReferencePort.reciterExists(reciterId)).thenReturn(true);
        when(planRepository.findById(new PlanId(planId))).thenReturn(Optional.of(plan));
        when(planRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var result = useCase.execute(input(studentId, planId, reciterId));

        assertEquals(reciterId, result.reciterId());
        assertEquals(8, result.ayahsPerBlock());
        assertEquals(2, result.blocksPerSession());
        assertEquals(new AyahRef(1, 1), plan.getCurrentPosition());
        assertEquals(0L, plan.getAyahStatesVersion());
        verify(planRepository).save(plan);
    }

    private UpdatePlanSettingsInput input(UUID studentId, UUID planId, UUID reciterId) {
        return new UpdatePlanSettingsInput(studentId, planId, reciterId, 8, 2);
    }

    private Plan createPlan(UUID studentId, UUID planId) {
        return Plan.create(
                new PlanId(planId),
                new StudentId(studentId),
                new ReciterId(UUID.randomUUID()),
                Direction.FRONT_TO_BACK,
                new AyahsPerBlock(5),
                new BlocksPerSession(3),
                List.of(new SurahBoundary(1, 7), new SurahBoundary(2, 5)),
                NOW
        );
    }
}
