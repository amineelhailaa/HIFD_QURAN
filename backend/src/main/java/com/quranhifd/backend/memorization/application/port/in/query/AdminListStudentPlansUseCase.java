package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import java.util.List;

public interface AdminListStudentPlansUseCase {
    List<PlanSummaryResult> execute(StudentId studentId);
}
