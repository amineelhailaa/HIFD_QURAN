package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.application.port.in.query.AdminListStudentPlansUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.ListStudentPlansUseCase;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminListStudentPlansUseCaseImpl implements AdminListStudentPlansUseCase {
    private final ListStudentPlansUseCase listStudentPlansUseCase;

    public AdminListStudentPlansUseCaseImpl(ListStudentPlansUseCase listStudentPlansUseCase) {
        this.listStudentPlansUseCase = listStudentPlansUseCase;
    }

    @Override
    public List<PlanSummaryResult> execute(StudentId studentId) {
        return listStudentPlansUseCase.execute(studentId);
    }
}
