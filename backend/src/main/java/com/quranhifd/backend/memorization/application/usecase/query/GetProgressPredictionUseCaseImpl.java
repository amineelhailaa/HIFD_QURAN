package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.ProgressPredictionInput;
import com.quranhifd.backend.memorization.application.dto.ProgressPredictionInput.AyahReference;
import com.quranhifd.backend.memorization.application.dto.ProgressPredictionInput.CompletedSessionSnapshot;
import com.quranhifd.backend.memorization.application.dto.ProgressPredictionInput.PaceSnapshot;
import com.quranhifd.backend.memorization.application.dto.ProgressPredictionInput.PlanSnapshot;
import com.quranhifd.backend.memorization.application.dto.ProgressPredictionInput.ProgressSnapshot;
import com.quranhifd.backend.memorization.application.dto.ProgressPredictionInput.StreakSnapshot;
import com.quranhifd.backend.memorization.application.dto.ProgressPredictionResult;
import com.quranhifd.backend.memorization.application.exception.InsufficientPredictionDataException;
import com.quranhifd.backend.memorization.application.port.in.query.GetProgressPredictionUseCase;
import com.quranhifd.backend.memorization.application.port.out.ProgressPredictionPort;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.domain.model.Block;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Session;
import com.quranhifd.backend.memorization.domain.model.Streak;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.repository.StreakActivityLogRepository;
import com.quranhifd.backend.memorization.domain.repository.StreakRepository;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.ProgressStatus;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class GetProgressPredictionUseCaseImpl implements GetProgressPredictionUseCase {

    private static final int ACTIVITY_HISTORY_DAYS = 30;
    private static final int MAX_COMPLETED_SESSIONS = 20;

    private final MemorizationAccessPolicy accessPolicy;
    private final SessionRepository sessionRepository;
    private final StreakRepository streakRepository;
    private final StreakActivityLogRepository streakActivityLogRepository;
    private final QuranReferencePort quranReferencePort;
    private final ProgressPredictionPort progressPredictionPort;

    public GetProgressPredictionUseCaseImpl(MemorizationAccessPolicy accessPolicy,
                                            SessionRepository sessionRepository,
                                            StreakRepository streakRepository,
                                            StreakActivityLogRepository streakActivityLogRepository,
                                            QuranReferencePort quranReferencePort,
                                            ProgressPredictionPort progressPredictionPort) {
        this.accessPolicy = accessPolicy;
        this.sessionRepository = sessionRepository;
        this.streakRepository = streakRepository;
        this.streakActivityLogRepository = streakActivityLogRepository;
        this.quranReferencePort = quranReferencePort;
        this.progressPredictionPort = progressPredictionPort;
    }

    @Override
    public ProgressPredictionResult execute(UUID studentId, UUID planId) {
        StudentId sId = new StudentId(studentId);
        PlanId pId = new PlanId(planId);
        Plan plan = accessPolicy.requireOwnedPlan(sId, pId);

        List<CompletedSessionSnapshot> completedSessions = sessionRepository.findAllByPlanId(pId).stream()
                .filter(session -> session.getStatus() == SessionStatus.FINISHED)
                .filter(session -> session.getCompletedAt() != null)
                .sorted(Comparator.comparing(Session::getCompletedAt).reversed())
                .limit(MAX_COMPLETED_SESSIONS)
                .map(this::toCompletedSessionSnapshot)
                .toList();

        if (completedSessions.isEmpty()) {
            throw new InsufficientPredictionDataException(pId);
        }

        LocalDate today = LocalDate.now();
        LocalDate planStartDate = plan.getCreatedAt().toLocalDate();
        LocalDate activityHistoryStart = planStartDate.isAfter(today) ? today : planStartDate;
        List<LocalDate> planActivityDates = streakActivityLogRepository.findActivityDates(
                sId,
                activityHistoryStart,
                today
        );
        List<LocalDate> activityDates = streakActivityLogRepository.findActivityDates(
                sId,
                today.minusDays(ACTIVITY_HISTORY_DAYS - 1L),
                today
        );

        Streak streak = streakRepository.findByStudentId(sId).orElseGet(() -> Streak.create(sId));
        PlanSnapshot planSnapshot = toPlanSnapshot(plan);
        ProgressSnapshot progressSnapshot = toProgressSnapshot(plan);

        ProgressPredictionInput input = new ProgressPredictionInput(
                planSnapshot,
                progressSnapshot,
                toPaceSnapshot(plan, progressSnapshot, completedSessions, planActivityDates, today),
                new StreakSnapshot(
                        streak.currentStreakOn(today),
                        streak.getLongestStreak(),
                        streak.getLastActiveDate(),
                        activityDates.size()
                ),
                completedSessions,
                activityDates
        );

        return progressPredictionPort.predict(input);
    }

    private PlanSnapshot toPlanSnapshot(Plan plan) {
        return new PlanSnapshot(
                plan.getId().id(),
                plan.getStatus(),
                plan.getDirection(),
                plan.getAyahsPerBlock().value(),
                plan.getBlocksPerSession().value(),
                toAyahReference(plan.getCurrentPosition()),
                plan.getAyahStatesVersion(),
                plan.getCreatedAt()
        );
    }

    private ProgressSnapshot toProgressSnapshot(Plan plan) {
        int memorized = (int) plan.getAyahStates().values().stream()
                .filter(status -> status == ProgressStatus.MEMORIZED)
                .count();
        int skipped = (int) plan.getAyahStates().values().stream()
                .filter(status -> status == ProgressStatus.SKIPPED)
                .count();
        int totalAyahs = quranReferencePort.getAllSurahBoundaries().stream()
                .mapToInt(SurahBoundaryData::ayahCount)
                .sum();
        int known = memorized + skipped;
        int remaining = Math.max(0, totalAyahs - known);
        double completionPct = totalAyahs > 0 ? known * 100.0 / totalAyahs : 0.0;
        int plannedDailyAyahs = plan.getAyahsPerBlock().value() * plan.getBlocksPerSession().value();

        return new ProgressSnapshot(totalAyahs, memorized, skipped, remaining, completionPct, plannedDailyAyahs);
    }

    private PaceSnapshot toPaceSnapshot(Plan plan,
                                        ProgressSnapshot progress,
                                        List<CompletedSessionSnapshot> completedSessions,
                                        List<LocalDate> planActivityDates,
                                        LocalDate today) {
        LocalDate planStartDate = plan.getCreatedAt().toLocalDate();
        int elapsedPlanDays = Math.max(1, (int) ChronoUnit.DAYS.between(planStartDate, today) + 1);
        int activePlanDays = (int) planActivityDates.stream().distinct().count();
        int missedPlanDays = Math.max(0, elapsedPlanDays - activePlanDays);
        int plannedDailyAyahs = plan.getAyahsPerBlock().value() * plan.getBlocksPerSession().value();
        int actualMemorizedAyahs = progress.totalMemorized();
        int expectedAyahsByNow = elapsedPlanDays * plannedDailyAyahs;
        int paceDeltaAyahs = actualMemorizedAyahs - expectedAyahsByNow;
        int estimatedDaysAtPlannedPace = plannedDailyAyahs > 0
                ? (int) Math.ceil(progress.remainingAyahs() / (double) plannedDailyAyahs)
                : 0;

        int recentAyahCount = completedSessions.stream()
                .mapToInt(CompletedSessionSnapshot::ayahCount)
                .sum();
        long recentActiveDays = completedSessions.stream()
                .map(CompletedSessionSnapshot::completedDate)
                .distinct()
                .count();
        LocalDate earliestRecentSessionDate = completedSessions.stream()
                .map(CompletedSessionSnapshot::completedDate)
                .min(LocalDate::compareTo)
                .orElse(today);
        int recentCalendarDays = Math.max(1, (int) ChronoUnit.DAYS.between(earliestRecentSessionDate, today) + 1);
        double recentAverageAyahsPerActiveDay = recentActiveDays > 0
                ? recentAyahCount / (double) recentActiveDays
                : 0.0;
        double recentAverageAyahsPerCalendarDay = recentAyahCount / (double) recentCalendarDays;

        return new PaceSnapshot(
                planStartDate,
                today,
                elapsedPlanDays,
                activePlanDays,
                missedPlanDays,
                plannedDailyAyahs,
                expectedAyahsByNow,
                actualMemorizedAyahs,
                paceDeltaAyahs,
                recentAverageAyahsPerActiveDay,
                recentAverageAyahsPerCalendarDay,
                estimatedDaysAtPlannedPace
        );
    }

    private CompletedSessionSnapshot toCompletedSessionSnapshot(Session session) {
        List<AyahRef> ayahRefs = session.getBlocks().stream()
                .sorted(Comparator.comparingInt(Block::getOrder))
                .flatMap(block -> block.getAyahRefs().stream())
                .toList();
        AyahRef first = ayahRefs.stream().findFirst().orElse(null);
        AyahRef last = ayahRefs.isEmpty() ? null : ayahRefs.get(ayahRefs.size() - 1);

        return new CompletedSessionSnapshot(
                session.getCompletedAt().toLocalDate(),
                ayahRefs.size(),
                toAyahReference(first),
                toAyahReference(last)
        );
    }

    private AyahReference toAyahReference(AyahRef ref) {
        if (Objects.isNull(ref)) {
            return null;
        }
        return new AyahReference(ref.surahRank(), ref.ayahRankInSurah());
    }
}
