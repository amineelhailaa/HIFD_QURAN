package com.quranhifd.backend.memorization.application.dto;

import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record StudentMemorizationPredictionProfile(
        StudentSnapshot student,
        PlanSnapshot activePlan,
        ProgressSnapshot progress,
        StudyRhythmSnapshot studyRhythm,
        List<SessionSnapshot> progressHistory,
        List<LocalDate> attendanceHistory,
        List<String> revisionSchedule,
        List<String> assessmentResults,
        List<String> riskSignals
) {
    public StudentMemorizationPredictionProfile {
        if (student == null) {
            throw new IllegalArgumentException("student must not be null");
        }
        if (activePlan == null) {
            throw new IllegalArgumentException("activePlan must not be null");
        }
        if (progress == null) {
            throw new IllegalArgumentException("progress must not be null");
        }
        if (studyRhythm == null) {
            throw new IllegalArgumentException("studyRhythm must not be null");
        }
        progressHistory = List.copyOf(progressHistory == null ? List.of() : progressHistory);
        attendanceHistory = List.copyOf(attendanceHistory == null ? List.of() : attendanceHistory);
        revisionSchedule = List.copyOf(revisionSchedule == null ? List.of() : revisionSchedule);
        assessmentResults = List.copyOf(assessmentResults == null ? List.of() : assessmentResults);
        riskSignals = List.copyOf(riskSignals == null ? List.of() : riskSignals);
    }

    public record StudentSnapshot(
            UUID studentId,
            String displayName,
            String language,
            UUID preferredReciterId
    ) { }

    public record PlanSnapshot(
            UUID planId,
            PlanStatus status,
            Direction direction,
            UUID reciterId,
            int ayahsPerBlock,
            int blocksPerSession,
            Integer currentSurahRank,
            Integer currentAyahRank,
            LocalDateTime createdAt
    ) { }

    public record ProgressSnapshot(
            int totalAyahs,
            int memorizedAyahs,
            int skippedAyahs,
            int remainingAyahs,
            double completionPercentage
    ) { }

    public record StudyRhythmSnapshot(
            int finishedSessions,
            int totalSessionAyahsCompleted,
            double averageAyahsPerFinishedSession,
            double averageDailyAyahs,
            int activeDaysLast30Days,
            LocalDate firstCompletedSessionDate,
            LocalDate lastCompletedSessionDate
    ) { }

    public record SessionSnapshot(
            UUID sessionId,
            SessionStatus status,
            int ayahsCovered,
            LocalDateTime createdAt,
            LocalDateTime completedAt
    ) { }
}
