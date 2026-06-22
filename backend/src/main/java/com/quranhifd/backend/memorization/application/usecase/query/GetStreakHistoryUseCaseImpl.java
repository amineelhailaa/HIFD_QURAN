package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.port.in.query.GetStreakHistoryUseCase;
import com.quranhifd.backend.memorization.domain.repository.StreakActivityLogRepository;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class GetStreakHistoryUseCaseImpl implements GetStreakHistoryUseCase {

    private final StreakActivityLogRepository repository;

    public GetStreakHistoryUseCaseImpl(StreakActivityLogRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<LocalDate> execute(StudentId studentId, LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("from date must not be after to date");
        }
        return repository.findActivityDates(studentId, from, to);
    }
}
