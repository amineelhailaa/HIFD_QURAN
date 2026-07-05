package com.quranhifd.backend.memorization.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.identity.infrastructure.out.persistence.entity.UserProfileEntity;
import com.quranhifd.backend.identity.infrastructure.out.persistence.jpa.UserProfileJpaRepository;
import com.quranhifd.backend.memorization.application.dto.StudentMemorizationPredictionProfile;
import com.quranhifd.backend.memorization.application.exception.MissingMemorizationPlanException;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.StudentMemorizationPredictionQueryPort;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.repository.StreakActivityLogRepository;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;
import com.quranhifd.backend.memorization.domain.values.ProgressStatus;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class StudentMemorizationPredictionQueryAdapter implements StudentMemorizationPredictionQueryPort {

    private final UserProfileJpaRepository userProfileJpaRepository;
    private final PlanRepository planRepository;
    private final SessionRepository sessionRepository;
    private final StreakActivityLogRepository streakActivityLogRepository;
    private final QuranReferencePort quranReferencePort;

    public StudentMemorizationPredictionQueryAdapter(
            UserProfileJpaRepository userProfileJpaRepository,
            PlanRepository planRepository,
            SessionRepository sessionRepository,
            StreakActivityLogRepository streakActivityLogRepository,
            QuranReferencePort quranReferencePort
    ) {
        this.userProfileJpaRepository = userProfileJpaRepository;
        this.planRepository = planRepository;
        this.sessionRepository = sessionRepository;
        this.streakActivityLogRepository = streakActivityLogRepository;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    public Optional<StudentMemorizationPredictionProfile> findPredictionProfile(UUID studentId) {
        Optional<UserProfileEntity> student = userProfileJpaRepository.findById(studentId);
        if (student.isEmpty()) {
            return Optional.empty();
        }

        Plan activePlan = planRepository.findAllByStudentId(new StudentId(studentId)).stream()
                .filter(plan -> plan.getStatus() == PlanStatus.IN_PROGRESS)
                .max(Comparator.comparing(Plan::getCreatedAt))
                .orElseThrow(() -> new MissingMemorizationPlanException(studentId));

        List<Session> sessions = sessionRepository.findAllByPlanId(activePlan.getId()).stream()
                .sorted(Comparator.comparing(Session::getCreatedAt))
                .toList();

        List<StudentMemorizationPredictionProfile.SessionSnapshot> history = sessions.stream()
                .map(this::toSessionSnapshot)
                .toList();

        List<StudentMemorizationPredictionProfile.SessionSnapshot> finishedSessions = history.stream()
                .filter(session -> session.status() == SessionStatus.FINISHED && session.completedAt() != null)
                .toList();

        int totalAyahs = quranReferencePort.getAllSurahBoundaries().stream()
                .mapToInt(SurahBoundaryData::ayahCount)
                .sum();
        int memorizedAyahs = (int) activePlan.getAyahStates().values().stream()
                .filter(status -> status == ProgressStatus.MEMORIZED)
                .count();
        int skippedAyahs = (int) activePlan.getAyahStates().values().stream()
                .filter(status -> status == ProgressStatus.SKIPPED)
                .count();
        int knownAyahs = memorizedAyahs + skippedAyahs;
        int remainingAyahs = Math.max(totalAyahs - knownAyahs, 0);
        double completionPercentage = totalAyahs == 0 ? 0.0 : knownAyahs * 100.0 / totalAyahs;

        LocalDate today = LocalDate.now();
        List<LocalDate> attendanceHistory = streakActivityLogRepository.findActivityDates(
                new StudentId(studentId),
                today.minusDays(29),
                today
        );

        int totalSessionAyahsCompleted = finishedSessions.stream()
                .mapToInt(StudentMemorizationPredictionProfile.SessionSnapshot::ayahsCovered)
                .sum();
        double averageAyahsPerFinishedSession = finishedSessions.isEmpty()
                ? 0.0
                : totalSessionAyahsCompleted * 1.0 / finishedSessions.size();
        int activeDays = attendanceHistory.size();
        double averageDailyAyahs = activeDays == 0 ? 0.0 : totalSessionAyahsCompleted * 1.0 / activeDays;

        LocalDate firstCompleted = finishedSessions.isEmpty()
                ? null
                : finishedSessions.getFirst().completedAt().toLocalDate();
        LocalDate lastCompleted = finishedSessions.isEmpty()
                ? null
                : finishedSessions.getLast().completedAt().toLocalDate();

        UserProfileEntity userProfile = student.get();
        return Optional.of(new StudentMemorizationPredictionProfile(
                new StudentMemorizationPredictionProfile.StudentSnapshot(
                        userProfile.getUserId(),
                        userProfile.getDisplayName(),
                        userProfile.getLanguage(),
                        userProfile.getPreferredReciterId()
                ),
                new StudentMemorizationPredictionProfile.PlanSnapshot(
                        activePlan.getId().id(),
                        activePlan.getStatus(),
                        activePlan.getDirection(),
                        activePlan.getReciterId().value(),
                        activePlan.getAyahsPerBlock().value(),
                        activePlan.getBlocksPerSession().value(),
                        activePlan.getCurrentPosition() == null ? null : activePlan.getCurrentPosition().surahRank(),
                        activePlan.getCurrentPosition() == null ? null : activePlan.getCurrentPosition().ayahRankInSurah(),
                        activePlan.getCreatedAt()
                ),
                new StudentMemorizationPredictionProfile.ProgressSnapshot(
                        totalAyahs,
                        memorizedAyahs,
                        skippedAyahs,
                        remainingAyahs,
                        completionPercentage
                ),
                new StudentMemorizationPredictionProfile.StudyRhythmSnapshot(
                        finishedSessions.size(),
                        totalSessionAyahsCompleted,
                        averageAyahsPerFinishedSession,
                        averageDailyAyahs,
                        activeDays,
                        firstCompleted,
                        lastCompleted
                ),
                history,
                attendanceHistory,
                List.of("No dedicated revision schedule is stored yet. Infer revision quality from consistency and completed sessions."),
                List.of("No assessment-result table is stored yet."),
                riskSignalsFor(finishedSessions.size(), averageDailyAyahs, activeDays)
        ));
    }

    private StudentMemorizationPredictionProfile.SessionSnapshot toSessionSnapshot(Session session) {
        int ayahsCovered = session.getBlocks().stream()
                .mapToInt(block -> block.getAyahRefs().size())
                .sum();
        return new StudentMemorizationPredictionProfile.SessionSnapshot(
                session.getId().id(),
                session.getStatus(),
                ayahsCovered,
                session.getCreatedAt(),
                session.getCompletedAt()
        );
    }

    private List<String> riskSignalsFor(int finishedSessions, double averageDailyAyahs, int activeDaysLast30Days) {
        List<String> signals = new java.util.ArrayList<>();
        if (finishedSessions < 3) {
            signals.add("Low number of finished sessions; prediction confidence should be conservative.");
        }
        if (averageDailyAyahs < 1.0) {
            signals.add("Average daily progress is below one ayah per active day.");
        }
        if (activeDaysLast30Days < 10) {
            signals.add("Student has fewer than 10 active study days in the last 30 days.");
        }
        return List.copyOf(signals);
    }
}
