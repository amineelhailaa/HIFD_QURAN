package com.quranhifd.backend.memorization.application.dto;

import java.time.LocalDate;
import java.util.List;

public record DashboardStreakResult(
        int currentStreak,
        int longestStreak,
        LocalDate lastActiveDate,
        boolean completedToday,
        List<LocalDate> recentActivityDates
) {
    public static DashboardStreakResult from(StreakResult streak, List<LocalDate> recentActivityDates) {
        return new DashboardStreakResult(
                streak.currentStreak(),
                streak.longestStreak(),
                streak.lastActiveDate(),
                streak.completedToday(),
                List.copyOf(recentActivityDates)
        );
    }
}
