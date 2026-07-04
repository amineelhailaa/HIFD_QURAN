package com.quranhifd.backend.memorization.application.port.in.query;

import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;

import java.util.List;
import java.util.UUID;

public interface AdminListStudentPlansUseCase {
    List<PlanSummaryResult> execute(UUID studentId);
}