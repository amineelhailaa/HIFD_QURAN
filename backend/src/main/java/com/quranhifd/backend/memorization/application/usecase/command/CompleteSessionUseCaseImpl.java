package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.port.in.command.CompleteSessionUseCase;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.model.Streak;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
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

    private final SessionRepository sessionRepository;
    private final PlanRepository planRepository;
    private final StreakRepository streakRepository;
    private final QuranReferencePort quranReferencePort;

    public CompleteSessionUseCaseImpl(SessionRepository sessionRepository,
                                      PlanRepository planRepository,
                                      StreakRepository streakRepository,
                                      QuranReferencePort quranReferencePort) {
        this.sessionRepository = sessionRepository;
        this.planRepository = planRepository;
        this.streakRepository = streakRepository;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    @Transactional
    public void execute(SessionId sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId.id()));

        Plan plan = planRepository.findById(session.getPlanId())
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        List<SurahBoundaryData> data = quranReferencePort.getAllSurahBoundaries();
        List<SurahBoundary> boundaries = data.stream()
                .map(d -> new SurahBoundary(d.surahRank(), d.ayahCount()))
                .toList();

        // Plan enforces staleness, finishes the session, marks progress, recomputes position
        plan.completeSession(session, boundaries, LocalDateTime.now());

        sessionRepository.save(session);
        planRepository.save(plan);

        StudentId studentId = plan.getStudentId();
        Streak streak = streakRepository.findByStudentId(studentId)
                .orElseGet(() -> Streak.create(studentId));
        streak.recordCompletion(LocalDate.now());
        streakRepository.save(streak);
    }
}
