package com.quranhifd.backend.memorization.application.dto;

import java.time.LocalDate;

public record StreakResult(
        int currentStreak,
        int longestStreak,
        LocalDate lastActiveDate,
        boolean completedToday
) { }
