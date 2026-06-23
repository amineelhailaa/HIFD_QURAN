package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.memorization.application.port.in.query.AdminGetStudentProgressUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.AdminGetStudentStreakUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.AdminListStudentPlansUseCase;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.PlanProgressResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.PlanSummaryResponse;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.StreakResponse;
import org.springframework.web.bind.annotation.*;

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
    public List<PlanSummaryResponse> listPlans(@PathVariable UUID studentId) {
        return listPlansUseCase.execute(studentId)
                .stream()
                .map(PlanSummaryResponse::from)
                .toList();
    }

    @GetMapping("/streak")
    public StreakResponse getStreak(@PathVariable UUID studentId) {
        return StreakResponse.from(getStreakUseCase.execute(studentId));
    }

    @GetMapping("/progress")
    public PlanProgressResponse getProgress(
            @PathVariable UUID studentId,
            @RequestParam UUID planId
    ) {
        return PlanProgressResponse.from(getProgressUseCase.execute(studentId, planId));
    }
}