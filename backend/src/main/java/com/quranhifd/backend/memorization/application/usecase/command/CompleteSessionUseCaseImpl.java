package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.port.in.command.CompleteSessionUseCase;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.model.Streak;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.repository.StreakActivityLogRepository;
import com.quranhifd.backend.memorization.domain.repository.StreakRepository;
import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.domain.values.SurahBoundary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CompleteSessionUseCaseImpl implements CompleteSessionUseCase {

    private final MemorizationAccessPolicy accessPolicy;
    private final SessionRepository sessionRepository;
    private final PlanRepository planRepository;
    private final StreakRepository streakRepository;
    private final StreakActivityLogRepository streakActivityLogRepository;
    private final QuranReferencePort quranReferencePort;

    public CompleteSessionUseCaseImpl(MemorizationAccessPolicy accessPolicy,
                                      SessionRepository sessionRepository,
                                      PlanRepository planRepository,
                                      StreakRepository streakRepository,
                                      StreakActivityLogRepository streakActivityLogRepository,
                                      QuranReferencePort quranReferencePort) {
        this.accessPolicy = accessPolicy;
        this.sessionRepository = sessionRepository;
        this.planRepository = planRepository;
        this.streakRepository = streakRepository;
        this.streakActivityLogRepository = streakActivityLogRepository;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    @Transactional
    public void execute(StudentId studentId, SessionId sessionId) {
        MemorizationAccessPolicy.OwnedSession owned = accessPolicy.requireOwnedSessionWithPlan(studentId, sessionId);
        Session session = owned.session();
        Plan plan = owned.plan();

        List<SurahBoundaryData> data = quranReferencePort.getAllSurahBoundaries();
        List<SurahBoundary> boundaries = data.stream()
                .map(d -> new SurahBoundary(d.surahRank(), d.ayahCount()))
                .toList();

        // Plan enforces staleness, finishes the session, marks progress, recomputes position
        plan.completeSession(session, boundaries, LocalDateTime.now());

        sessionRepository.save(session);
        planRepository.save(plan);

        Streak streak = streakRepository.findByStudentId(studentId)
                .orElseGet(() -> Streak.create(studentId));
        streak.recordCompletion(LocalDate.now());
        streakRepository.save(streak);

        streakActivityLogRepository.recordActivity(studentId, LocalDate.now());
    }
}
