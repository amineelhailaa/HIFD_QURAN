package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.domain.repository.StreakActivityLogRepository;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetStreakHistoryUseCaseImplTest {
    private final StreakActivityLogRepository repository = mock(StreakActivityLogRepository.class);
    private final GetStreakHistoryUseCaseImpl useCase = new GetStreakHistoryUseCaseImpl(repository);

    @Test
    void returnsActivityDatesInRange() {
        UUID studentUuid = UUID.randomUUID();
        StudentId studentId = new StudentId(studentUuid);
        LocalDate from = LocalDate.of(2026, 6, 1);
        LocalDate to = LocalDate.of(2026, 6, 30);
        List<LocalDate> expected = List.of(LocalDate.of(2026, 6, 5), LocalDate.of(2026, 6, 10));

        when(repository.findActivityDates(studentId, from, to)).thenReturn(expected);

        List<LocalDate> result = useCase.execute(studentUuid, from, to);

        assertEquals(expected, result);
    }

    @Test
    void throwsExceptionWhenFromAfterTo() {
        UUID studentUuid = UUID.randomUUID();
        LocalDate from = LocalDate.of(2026, 6, 30);
        LocalDate to = LocalDate.of(2026, 6, 1);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(studentUuid, from, to));
    }
}
