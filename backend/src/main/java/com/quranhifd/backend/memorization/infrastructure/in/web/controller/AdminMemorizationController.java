package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.memorization.application.dto.PlanProgressResult;
import com.quranhifd.backend.memorization.application.dto.PlanSummaryResult;
import com.quranhifd.backend.memorization.application.dto.StreakResult;
import com.quranhifd.backend.memorization.application.port.in.query.AdminGetStudentProgressUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.AdminGetStudentStreakUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.AdminListStudentPlansUseCase;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/students/{studentId}/memorization")
public class AdminMemorizationController {

    private final AdminListStudentPlansUseCase listPlansUseCase;
    private final AdminGetStudentStreakUseCase getStreakUseCase;
    private final AdminGetStudentProgressUseCase getProgressUseCase;

    public AdminMemorizationController(
            AdminListStudentPlansUseCase listPlansUseCase,
            AdminGetStudentStreakUseCase getStreakUseCase,
            AdminGetStudentProgressUseCase getProgressUseCase
    ) {
        this.listPlansUseCase = listPlansUseCase;
        this.getStreakUseCase = getStreakUseCase;
        this.getProgressUseCase = getProgressUseCase;
    }

    @GetMapping("/plans")
    public List<PlanSummaryResult> listPlans(@PathVariable UUID studentId) {
        return listPlansUseCase.execute(new StudentId(studentId));
    }

    @GetMapping("/streak")
    public StreakResult getStreak(@PathVariable UUID studentId) {
        return getStreakUseCase.execute(new StudentId(studentId));
    }

    @GetMapping("/progress")
    public PlanProgressResult getProgress(
            @PathVariable UUID studentId,
            @RequestParam UUID planId
    ) {
        return getProgressUseCase.execute(new StudentId(studentId), new PlanId(planId));
    }
}
