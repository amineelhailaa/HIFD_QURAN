package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.StreakResult;

import java.time.LocalDate;

public record StreakResponse(
        int currentStreak,
        int longestStreak,
        LocalDate lastActiveDate,
        boolean completedToday
) {
    public static StreakResponse from(StreakResult result) {
        return new StreakResponse(
                result.currentStreak(),
                result.longestStreak(),
                result.lastActiveDate(),
                result.completedToday()
        );
    }
}
