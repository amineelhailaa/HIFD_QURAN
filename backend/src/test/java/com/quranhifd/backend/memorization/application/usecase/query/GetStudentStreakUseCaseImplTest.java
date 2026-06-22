package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.StreakResult;
import com.quranhifd.backend.memorization.domain.model.Streak;
import com.quranhifd.backend.memorization.domain.repository.StreakRepository;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetStudentStreakUseCaseImplTest {

    private final StreakRepository streakRepository = mock(StreakRepository.class);
    private final GetStudentStreakUseCaseImpl useCase = new GetStudentStreakUseCaseImpl(streakRepository);

    @Test
    void mapsStoredStreakToResult() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        Streak streak = Streak.reconstitute(studentId, 5, 9, LocalDate.now());
        when(streakRepository.findByStudentId(studentId)).thenReturn(Optional.of(streak));

        StreakResult result = useCase.execute(studentId);

        assertEquals(5, result.currentStreak());
        assertEquals(9, result.longestStreak());
        assertTrue(result.completedToday(), "lastActiveDate == today should mark completedToday");
    }

    @Test
    void completedTodayIsFalseWhenLastActiveIsNotToday() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        Streak streak = Streak.reconstitute(studentId, 2, 4, LocalDate.now().minusDays(1));
        when(streakRepository.findByStudentId(studentId)).thenReturn(Optional.of(streak));

        StreakResult result = useCase.execute(studentId);

        assertFalse(result.completedToday());
        assertEquals(2, result.currentStreak());
    }

    @Test
    void absentStreakYieldsZeroedResult() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        when(streakRepository.findByStudentId(studentId)).thenReturn(Optional.empty());

        StreakResult result = useCase.execute(studentId);

        assertEquals(0, result.currentStreak());
        assertEquals(0, result.longestStreak());
        assertNull(result.lastActiveDate());
        assertFalse(result.completedToday());
    }
}
