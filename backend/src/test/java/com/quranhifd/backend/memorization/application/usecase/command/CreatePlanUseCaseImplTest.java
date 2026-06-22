package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.dto.CreatePlanInput;
import com.quranhifd.backend.memorization.application.exception.ActivePlanExistsException;
import com.quranhifd.backend.memorization.application.exception.ReciterNotFoundException;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.repository.StreakRepository;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreatePlanUseCaseImplTest {

    private final PlanRepository planRepository = mock(PlanRepository.class);
    private final StreakRepository streakRepository = mock(StreakRepository.class);
    private final QuranReferencePort quranReferencePort = mock(QuranReferencePort.class);

    private final CreatePlanUseCaseImpl useCase = new CreatePlanUseCaseImpl(
            planRepository, streakRepository, quranReferencePort);

    private CreatePlanInput input(UUID reciterId) {
        return new CreatePlanInput(UUID.randomUUID(), reciterId, Direction.FRONT_TO_BACK, 3, 2);
    }

    @Test
    void rejectsUnknownReciter() {
        UUID reciterId = UUID.randomUUID();
        when(quranReferencePort.reciterExists(reciterId)).thenReturn(false);

        assertThrows(ReciterNotFoundException.class, () -> useCase.execute(input(reciterId)));

        verify(planRepository, never()).save(any());
    }

    @Test
    void createsPlanWhenReciterExists() {
        UUID reciterId = UUID.randomUUID();
        when(quranReferencePort.reciterExists(reciterId)).thenReturn(true);
        when(planRepository.findAllByStudentId(any())).thenReturn(List.of());
        when(quranReferencePort.getAllSurahBoundaries()).thenReturn(List.of(
                new SurahBoundaryData(1, 7),
                new SurahBoundaryData(2, 5),
                new SurahBoundaryData(3, 3)));
        when(planRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(streakRepository.findByStudentId(any())).thenReturn(Optional.empty());

        PlanId result = useCase.execute(input(reciterId));

        assertNotNull(result);
        verify(planRepository).save(any(Plan.class));
    }
}
