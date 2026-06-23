package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.StreakResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetStudentStreakUseCase;
import com.quranhifd.backend.memorization.domain.model.Streak;
import com.quranhifd.backend.memorization.domain.repository.StreakRepository;
import com.quranhifd.backend.memorization.domain.values.StudentId;

import java.time.LocalDate;
import java.util.UUID;

public class GetStudentStreakUseCaseImpl implements GetStudentStreakUseCase {

    private final StreakRepository streakRepository;

    public GetStudentStreakUseCaseImpl(StreakRepository streakRepository) {
        this.streakRepository = streakRepository;
    }

    @Override
    public StreakResult execute(UUID studentId) {
        return streakRepository.findByStudentId(new StudentId(studentId))
                .map(this::toResult)
                .orElseGet(() -> new StreakResult(0, 0, null, false));
    }

    private StreakResult toResult(Streak streak) {
        boolean completedToday = LocalDate.now().equals(streak.getLastActiveDate());
        return new StreakResult(
                streak.getCurrentStreak(),
                streak.getLongestStreak(),
                streak.getLastActiveDate(),
                completedToday
        );
    }
}