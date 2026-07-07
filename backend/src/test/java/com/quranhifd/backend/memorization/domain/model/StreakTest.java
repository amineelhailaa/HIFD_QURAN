package com.quranhifd.backend.memorization.domain.model;

import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class StreakTest {

    private static final LocalDate DAY = LocalDate.of(2026, 6, 21);

    private Streak newStreak() {
        return Streak.create(new StudentId(UUID.randomUUID()));
    }

    @Test
    void createYieldsZeroedStreak() {
        Streak streak = newStreak();
        assertEquals(0, streak.getCurrentStreak());
        assertEquals(0, streak.getLongestStreak());
        assertNull(streak.getLastActiveDate());
    }

    @Test
    void firstCompletionStartsStreakAtOne() {
        Streak streak = newStreak();
        streak.recordCompletion(DAY);

        assertEquals(1, streak.getCurrentStreak());
        assertEquals(1, streak.getLongestStreak());
        assertEquals(DAY, streak.getLastActiveDate());
    }

    @Test
    void consecutiveDayIncrementsStreak() {
        Streak streak = newStreak();
        streak.recordCompletion(DAY);
        streak.recordCompletion(DAY.plusDays(1));

        assertEquals(2, streak.getCurrentStreak());
        assertEquals(2, streak.getLongestStreak());
        assertEquals(DAY.plusDays(1), streak.getLastActiveDate());
    }

    @Test
    void sameDayRepeatIsNoOp() {
        Streak streak = newStreak();
        streak.recordCompletion(DAY);
        streak.recordCompletion(DAY);

        assertEquals(1, streak.getCurrentStreak());
        assertEquals(1, streak.getLongestStreak());
        assertEquals(DAY, streak.getLastActiveDate());
    }

    @Test
    void gapResetsCurrentStreakToOne() {
        Streak streak = newStreak();
        streak.recordCompletion(DAY);
        streak.recordCompletion(DAY.plusDays(3)); // 2-day gap

        assertEquals(1, streak.getCurrentStreak());
        assertEquals(DAY.plusDays(3), streak.getLastActiveDate());
    }

    @Test
    void longestStreakIsPreservedWhenCurrentResets() {
        Streak streak = newStreak();
        streak.recordCompletion(DAY);                 // current 1, longest 1
        streak.recordCompletion(DAY.plusDays(1));     // current 2, longest 2
        streak.recordCompletion(DAY.plusDays(2));     // current 3, longest 3
        streak.recordCompletion(DAY.plusDays(10));    // gap -> current 1

        assertEquals(1, streak.getCurrentStreak());
        assertEquals(3, streak.getLongestStreak());
    }

    @Test
    void currentStreakOnReturnsStoredValueForTodayOrNextDay() {
        Streak streak = newStreak();
        streak.recordCompletion(DAY);
        streak.recordCompletion(DAY.plusDays(1));

        assertEquals(2, streak.currentStreakOn(DAY.plusDays(1)));
        assertEquals(2, streak.currentStreakOn(DAY.plusDays(2)));
    }

    @Test
    void currentStreakOnExpiresAfterMissedDay() {
        Streak streak = newStreak();
        streak.recordCompletion(DAY);
        streak.recordCompletion(DAY.plusDays(1));

        assertEquals(0, streak.currentStreakOn(DAY.plusDays(3)));
        assertEquals(2, streak.getLongestStreak());
    }

    @Test
    void completedOnIsTrueOnlyForLastActiveDate() {
        Streak streak = newStreak();
        streak.recordCompletion(DAY);

        assertTrue(streak.completedOn(DAY));
        assertFalse(streak.completedOn(DAY.plusDays(1)));
    }

    @Test
    void rejectsNullDate() {
        Streak streak = newStreak();
        assertThrows(NullPointerException.class, () -> streak.recordCompletion(null));
    }
}
