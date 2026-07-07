package com.quranhifd.backend.memorization.domain.model;

import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Per-student memorization streak: the number of consecutive calendar days
 * (server time) on which the student completed at least one session.
 *
 * <p>Identified by {@link StudentId}. A streak is created (zeroed) when a
 * student starts their first plan, then advanced via {@link #recordCompletion}
 * each time a session is completed.
 */
public class Streak {

    private final StudentId studentId;
    private int currentStreak;
    private int longestStreak;
    private LocalDate lastActiveDate;

    private Streak(StudentId studentId, int currentStreak, int longestStreak, LocalDate lastActiveDate) {
        this.studentId = Objects.requireNonNull(studentId, "studentId must not be null");
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
        this.lastActiveDate = lastActiveDate;
    }

    /** A brand-new streak: nothing completed yet. */
    public static Streak create(StudentId studentId) {
        return new Streak(studentId, 0, 0, null);
    }

    /** Reconstitute from persistence — trusts the stored state. */
    public static Streak reconstitute(StudentId studentId, int currentStreak,
                                      int longestStreak, LocalDate lastActiveDate) {
        return new Streak(studentId, currentStreak, longestStreak, lastActiveDate);
    }

    /**
     * Record that the student completed a session on {@code today}. Idempotent
     * within a single day — completing a second session today does not change
     * the streak.
     */
    public void recordCompletion(LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");
        if (today.equals(lastActiveDate)) {
            return; // already counted today
        }
        if (lastActiveDate != null && today.equals(lastActiveDate.plusDays(1))) {
            currentStreak++;
        } else {
            currentStreak = 1; // first ever, or a gap broke the streak
        }
        longestStreak = Math.max(longestStreak, currentStreak);
        lastActiveDate = today;
    }

    public int currentStreakOn(LocalDate date) {
        Objects.requireNonNull(date, "date must not be null");
        if (lastActiveDate == null) {
            return 0;
        }
        if (date.equals(lastActiveDate) || date.equals(lastActiveDate.plusDays(1)) || date.isBefore(lastActiveDate)) {
            return currentStreak;
        }
        return 0;
    }

    public boolean completedOn(LocalDate date) {
        Objects.requireNonNull(date, "date must not be null");
        return date.equals(lastActiveDate);
    }

    public StudentId getStudentId() { return studentId; }
    public int getCurrentStreak() { return currentStreak; }
    public int getLongestStreak() { return longestStreak; }
    public LocalDate getLastActiveDate() { return lastActiveDate; }
}
