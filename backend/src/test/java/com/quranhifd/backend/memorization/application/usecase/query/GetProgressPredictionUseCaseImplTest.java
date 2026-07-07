package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.ProgressPredictionInput;
import com.quranhifd.backend.memorization.application.dto.ProgressPredictionResult;
import com.quranhifd.backend.memorization.application.exception.InsufficientPredictionDataException;
import com.quranhifd.backend.memorization.application.exception.PlanNotFoundException;
import com.quranhifd.backend.memorization.application.port.out.ProgressPredictionPort;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Block;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.model.Streak;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.repository.StreakActivityLogRepository;
import com.quranhifd.backend.memorization.domain.repository.StreakRepository;
import com.quranhifd.backend.memorization.domain.values.*;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GetProgressPredictionUseCaseImplTest {

    private final PlanRepository planRepository = mock(PlanRepository.class);
    private final SessionRepository sessionRepository = mock(SessionRepository.class);
    private final StreakRepository streakRepository = mock(StreakRepository.class);
    private final StreakActivityLogRepository activityLogRepository = mock(StreakActivityLogRepository.class);
    private final QuranReferencePort quranReferencePort = mock(QuranReferencePort.class);
    private final ProgressPredictionPort predictionPort = mock(ProgressPredictionPort.class);
    private final MemorizationAccessPolicy accessPolicy =
            new MemorizationAccessPolicy(planRepository, sessionRepository);

    private final GetProgressPredictionUseCaseImpl useCase = new GetProgressPredictionUseCaseImpl(
            accessPolicy,
            sessionRepository,
            streakRepository,
            activityLogRepository,
            quranReferencePort,
            predictionPort
    );

    @Test
    void ownedPlanWithCompletedSessionsBuildsSanitizedInput() {
        UUID studentId = UUID.randomUUID();
        Plan plan = plan(studentId, 5, 2);
        Session completedSession = completedSession(plan.getId(), LocalDateTime.of(2026, 7, 1, 10, 0));
        Streak streak = Streak.reconstitute(new StudentId(studentId), 4, 9, LocalDate.now().minusDays(3));
        ProgressPredictionResult expected = result(plan.getId().id());

        when(planRepository.findById(plan.getId())).thenReturn(Optional.of(plan));
        when(sessionRepository.findAllByPlanId(plan.getId())).thenReturn(List.of(completedSession));
        when(streakRepository.findByStudentId(new StudentId(studentId))).thenReturn(Optional.of(streak));
        when(activityLogRepository.findActivityDates(any(), any(), any()))
                .thenReturn(List.of(LocalDate.of(2026, 6, 30), LocalDate.of(2026, 7, 1)));
        when(quranReferencePort.getAllSurahBoundaries())
                .thenReturn(List.of(new SurahBoundaryData(1, 7), new SurahBoundaryData(2, 5)));
        when(predictionPort.predict(any())).thenReturn(expected);

        ProgressPredictionResult actual = useCase.execute(studentId, plan.getId().id());

        assertEquals(expected, actual);
        ArgumentCaptor<ProgressPredictionInput> captor = ArgumentCaptor.forClass(ProgressPredictionInput.class);
        verify(predictionPort).predict(captor.capture());
        ProgressPredictionInput input = captor.getValue();

        assertEquals(plan.getId().id(), input.plan().planId());
        assertEquals(10, input.progress().plannedDailyAyahs());
        assertEquals(2, input.progress().totalMemorized());
        assertEquals(1, input.progress().totalSkipped());
        int elapsedPlanDays = Math.max(1, (int) ChronoUnit.DAYS.between(
                plan.getCreatedAt().toLocalDate(),
                LocalDate.now()
        ) + 1);
        assertEquals(plan.getCreatedAt().toLocalDate(), input.pace().planStartDate());
        assertEquals(LocalDate.now(), input.pace().today());
        assertEquals(elapsedPlanDays, input.pace().elapsedPlanDays());
        assertEquals(2, input.pace().activePlanDays());
        assertEquals(Math.max(0, elapsedPlanDays - 2), input.pace().missedPlanDays());
        assertEquals(10, input.pace().plannedDailyAyahs());
        assertEquals(elapsedPlanDays * 10, input.pace().expectedAyahsByNow());
        assertEquals(2, input.pace().actualMemorizedAyahs());
        assertEquals(2 - (elapsedPlanDays * 10), input.pace().paceDeltaAyahs());
        assertEquals(2.0, input.pace().recentAverageAyahsPerActiveDay());
        assertTrue(input.pace().recentAverageAyahsPerCalendarDay() > 0);
        assertEquals(1, input.pace().estimatedDaysAtPlannedPace());
        assertEquals(0, input.streak().currentStreak());
        assertEquals(9, input.streak().longestStreak());
        assertEquals(2, input.streak().recentActiveDayCount());
        assertEquals(1, input.recentCompletedSessions().size());
    }

    @Test
    void planOwnedByAnotherStudentStillReturnsPlanNotFound() {
        UUID currentStudentId = UUID.randomUUID();
        Plan plan = plan(UUID.randomUUID(), 5, 2);
        when(planRepository.findById(plan.getId())).thenReturn(Optional.of(plan));

        assertThrows(PlanNotFoundException.class, () -> useCase.execute(currentStudentId, plan.getId().id()));
        verifyNoInteractions(predictionPort);
    }

    @Test
    void noCompletedSessionsThrowsInsufficientPredictionData() {
        UUID studentId = UUID.randomUUID();
        Plan plan = plan(studentId, 5, 2);
        when(planRepository.findById(plan.getId())).thenReturn(Optional.of(plan));
        when(sessionRepository.findAllByPlanId(plan.getId())).thenReturn(List.of());

        assertThrows(InsufficientPredictionDataException.class, () -> useCase.execute(studentId, plan.getId().id()));
        verifyNoInteractions(predictionPort);
    }

    @Test
    void predictionInputDoesNotCarryStudentIdentity() {
        UUID studentId = UUID.randomUUID();
        Plan plan = plan(studentId, 5, 2);
        when(planRepository.findById(plan.getId())).thenReturn(Optional.of(plan));
        when(sessionRepository.findAllByPlanId(plan.getId()))
                .thenReturn(List.of(completedSession(plan.getId(), LocalDateTime.of(2026, 7, 1, 10, 0))));
        when(streakRepository.findByStudentId(new StudentId(studentId))).thenReturn(Optional.empty());
        when(activityLogRepository.findActivityDates(any(), any(), any())).thenReturn(List.of());
        when(quranReferencePort.getAllSurahBoundaries()).thenReturn(List.of(new SurahBoundaryData(1, 7)));
        when(predictionPort.predict(any())).thenReturn(result(plan.getId().id()));

        useCase.execute(studentId, plan.getId().id());

        ArgumentCaptor<ProgressPredictionInput> captor = ArgumentCaptor.forClass(ProgressPredictionInput.class);
        verify(predictionPort).predict(captor.capture());
        String inputText = captor.getValue().toString();
        assertFalse(inputText.contains(studentId.toString()));
    }

    private Plan plan(UUID studentId, int ayahsPerBlock, int blocksPerSession) {
        HashMap<AyahRef, ProgressStatus> states = new HashMap<>();
        states.put(new AyahRef(1, 1), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(1, 2), ProgressStatus.MEMORIZED);
        states.put(new AyahRef(2, 1), ProgressStatus.SKIPPED);

        return Plan.reconstitute(
                new PlanId(UUID.randomUUID()),
                new StudentId(studentId),
                new ReciterId(UUID.randomUUID()),
                Direction.FRONT_TO_BACK,
                new AyahsPerBlock(ayahsPerBlock),
                new BlocksPerSession(blocksPerSession),
                new AyahRef(1, 3),
                PlanStatus.IN_PROGRESS,
                states,
                2L,
                LocalDateTime.of(2026, 6, 1, 9, 0)
        );
    }

    private Session completedSession(PlanId planId, LocalDateTime completedAt) {
        Block block = new Block(
                new BlockId(UUID.randomUUID()),
                List.of(new AyahRef(1, 1), new AyahRef(1, 2)),
                BlockPhase.COMPLETED,
                0
        );
        return new Session(
                new SessionId(UUID.randomUUID()),
                planId,
                List.of(block),
                1L,
                SessionStatus.FINISHED,
                completedAt.minusMinutes(30),
                completedAt
        );
    }

    private ProgressPredictionResult result(UUID planId) {
        return new ProgressPredictionResult(
                planId,
                LocalDateTime.of(2026, 7, 7, 12, 0),
                LocalDate.of(2026, 12, 14),
                160,
                ProgressPredictionResult.Confidence.MEDIUM,
                new ProgressPredictionResult.Insight<>(ProgressPredictionResult.PaceTrendLevel.STEADY, "Steady pace."),
                new ProgressPredictionResult.Insight<>(ProgressPredictionResult.RiskLevel.LOW, "Low risk."),
                new ProgressPredictionResult.RecommendedDailyTarget(10, "Keep going."),
                "Estimate based on recent sessions.",
                "This prediction is an estimate, not a guarantee."
        );
    }
}
