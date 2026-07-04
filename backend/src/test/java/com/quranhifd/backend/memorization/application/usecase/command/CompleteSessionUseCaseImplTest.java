package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.exception.PlanNotFoundException;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CompleteSessionUseCaseImplTest {

    private final MemorizationAccessPolicy accessPolicy = mock(MemorizationAccessPolicy.class);
    private final SessionRepository sessionRepository = mock(SessionRepository.class);
    private final PlanRepository planRepository = mock(PlanRepository.class);
    private final StreakRepository streakRepository = mock(StreakRepository.class);
    private final StreakActivityLogRepository streakActivityLogRepository = mock(StreakActivityLogRepository.class);
    private final QuranReferencePort quranReferencePort = mock(QuranReferencePort.class);

    private final CompleteSessionUseCaseImpl useCase = new CompleteSessionUseCaseImpl(
            accessPolicy, sessionRepository, planRepository, streakRepository, streakActivityLogRepository, quranReferencePort);

    private static final List<SurahBoundary> BOUNDARIES = List.of(
            new SurahBoundary(1, 7),
            new SurahBoundary(2, 5),
            new SurahBoundary(3, 3)
    );

    @Test
    void completingSessionRecordsStreakForToday() {
        UUID studentId = UUID.randomUUID();
        Plan plan = Plan.create(
                new PlanId(UUID.randomUUID()), new StudentId(studentId), new ReciterId(UUID.randomUUID()), Direction.FRONT_TO_BACK,
                new AyahsPerBlock(3), new BlocksPerSession(2), BOUNDARIES,
                LocalDateTime.of(2026, 6, 21, 10, 0));

        Session session = completedSession(plan);

        when(accessPolicy.requireOwnedSessionWithPlan(new StudentId(studentId), session.getId()))
                .thenReturn(new MemorizationAccessPolicy.OwnedSession(session, plan));
        when(quranReferencePort.getAllSurahBoundaries()).thenReturn(List.of(
                new SurahBoundaryData(1, 7),
                new SurahBoundaryData(2, 5),
                new SurahBoundaryData(3, 3)));
        when(streakRepository.findByStudentId(new StudentId(studentId))).thenReturn(Optional.empty());

        useCase.execute(studentId, session.getId().id());

        ArgumentCaptor<Streak> captor = ArgumentCaptor.forClass(Streak.class);
        verify(streakRepository).save(captor.capture());
        Streak saved = captor.getValue();
        assertEquals(1, saved.getCurrentStreak());
        assertEquals(LocalDate.now(), saved.getLastActiveDate());
        verify(streakActivityLogRepository).recordActivity(new StudentId(studentId), LocalDate.now());
    }

    @Test
    void advancesExistingStreakOnConsecutiveDay() {
        UUID studentId = UUID.randomUUID();
        Plan plan = Plan.create(
                new PlanId(UUID.randomUUID()), new StudentId(studentId), new ReciterId(UUID.randomUUID()), Direction.FRONT_TO_BACK,
                new AyahsPerBlock(3), new BlocksPerSession(2), BOUNDARIES,
                LocalDateTime.of(2026, 6, 21, 10, 0));

        Session session = completedSession(plan);
        Streak existing = Streak.reconstitute(new StudentId(studentId), 4, 4, LocalDate.now().minusDays(1));

        when(accessPolicy.requireOwnedSessionWithPlan(new StudentId(studentId), session.getId()))
                .thenReturn(new MemorizationAccessPolicy.OwnedSession(session, plan));
        when(quranReferencePort.getAllSurahBoundaries()).thenReturn(List.of(
                new SurahBoundaryData(1, 7),
                new SurahBoundaryData(2, 5),
                new SurahBoundaryData(3, 3)));
        when(streakRepository.findByStudentId(new StudentId(studentId))).thenReturn(Optional.of(existing));

        useCase.execute(studentId, session.getId().id());

        ArgumentCaptor<Streak> captor = ArgumentCaptor.forClass(Streak.class);
        verify(streakRepository).save(captor.capture());
        assertEquals(5, captor.getValue().getCurrentStreak());
        verify(streakActivityLogRepository).recordActivity(new StudentId(studentId), LocalDate.now());
    }

    @Test
    void rejectsSessionOwnedByAnotherStudent() {
        UUID attacker = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        when(accessPolicy.requireOwnedSessionWithPlan(new StudentId(attacker), new SessionId(sessionId)))
                .thenThrow(new PlanNotFoundException(new PlanId(UUID.randomUUID())));

        assertThrows(PlanNotFoundException.class, () -> useCase.execute(attacker, sessionId));

        verify(streakRepository, never()).save(any());
        verify(sessionRepository, never()).save(any());
        verify(planRepository, never()).save(any());
    }

    /** A single-block session covering 1:1-1:3, advanced fully to COMPLETED. */
    private Session completedSession(Plan plan) {
        Session session = new Session(
                new SessionId(UUID.randomUUID()),
                plan.getId(),
                List.of(new Block(new BlockId(UUID.randomUUID()),
                        List.of(new AyahRef(1, 1), new AyahRef(1, 2), new AyahRef(1, 3)), 0)),
                plan.getAyahStatesVersion(),
                LocalDateTime.of(2026, 6, 21, 10, 0));
        BlockId bid = session.getBlocks().get(0).getId();
        session.advanceBlock(bid, BlockPhase.PRACTICE);
        session.advanceBlock(bid, BlockPhase.TEST);
        session.advanceBlock(bid, BlockPhase.COMPLETED);
        return session;
    }
}
