package com.quranhifd.backend.memorization.application.dto;

import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record ProgressPredictionInput(
        PlanSnapshot plan,
        ProgressSnapshot progress,
        PaceSnapshot pace,
        StreakSnapshot streak,
        List<CompletedSessionSnapshot> recentCompletedSessions,
        List<LocalDate> recentActivityDates
) {
    public ProgressPredictionInput {
        Objects.requireNonNull(plan, "plan must not be null");
        Objects.requireNonNull(progress, "progress must not be null");
        Objects.requireNonNull(pace, "pace must not be null");
        Objects.requireNonNull(streak, "streak must not be null");
        recentCompletedSessions = List.copyOf(Objects.requireNonNull(
                recentCompletedSessions, "recentCompletedSessions must not be null"));
        recentActivityDates = List.copyOf(Objects.requireNonNull(
                recentActivityDates, "recentActivityDates must not be null"));
    }

    public record PlanSnapshot(
            UUID planId,
            PlanStatus status,
            Direction direction,
            int ayahsPerBlock,
            int blocksPerSession,
            AyahReference currentPosition,
            long ayahStatesVersion,
            LocalDateTime createdAt
    ) { }

    public record ProgressSnapshot(
            int totalAyahs,
            int totalMemorized,
            int totalSkipped,
            int remainingAyahs,
            double completionPct,
            int plannedDailyAyahs
    ) { }

    public record PaceSnapshot(
            LocalDate planStartDate,
            LocalDate today,
            int elapsedPlanDays,
            int activePlanDays,
            int missedPlanDays,
            int plannedDailyAyahs,
            int expectedAyahsByNow,
            int actualMemorizedAyahs,
            int paceDeltaAyahs,
            double recentAverageAyahsPerActiveDay,
            double recentAverageAyahsPerCalendarDay,
            int estimatedDaysAtPlannedPace
    ) { }

    public record StreakSnapshot(
            int currentStreak,
            int longestStreak,
            LocalDate lastActiveDate,
            int recentActiveDayCount
    ) { }

    public record CompletedSessionSnapshot(
            LocalDate completedDate,
            int ayahCount,
            AyahReference firstAyah,
            AyahReference lastAyah
    ) { }

    public record AyahReference(int surahRank, int ayahRankInSurah) { }
}
