package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.StreakResult;
import com.quranhifd.backend.memorization.application.port.in.query.AdminGetStudentStreakUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetStudentStreakUseCase;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.stereotype.Service;

@Service
public class AdminGetStudentStreakUseCaseImpl implements AdminGetStudentStreakUseCase {
    private final GetStudentStreakUseCase getStudentStreakUseCase;

    public AdminGetStudentStreakUseCaseImpl(GetStudentStreakUseCase getStudentStreakUseCase) {
        this.getStudentStreakUseCase = getStudentStreakUseCase;
    }

    @Override
    public StreakResult execute(StudentId studentId) {
        return getStudentStreakUseCase.execute(studentId);
    }
}
