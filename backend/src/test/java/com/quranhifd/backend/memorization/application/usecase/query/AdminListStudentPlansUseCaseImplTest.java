package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.application.port.in.query.ListStudentPlansUseCase;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminListStudentPlansUseCaseImplTest {
    private final ListStudentPlansUseCase listStudentPlansUseCase = mock(ListStudentPlansUseCase.class);
    private final AdminListStudentPlansUseCaseImpl useCase = new AdminListStudentPlansUseCaseImpl(listStudentPlansUseCase);

    @Test
    void delegatesToListStudentPlans() {
        StudentId studentId = new StudentId(UUID.randomUUID());
        List<PlanSummaryResult> expected = List.of();
        when(listStudentPlansUseCase.execute(studentId)).thenReturn(expected);

        List<PlanSummaryResult> result = useCase.execute(studentId);

        assertEquals(expected, result);
    }
}
