package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.in.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.port.in.query.GetMemorizationDashboardUseCase;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.DashboardResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/memorization/dashboard")
public class MemorizationDashboardController {

    private final GetMemorizationDashboardUseCase getMemorizationDashboardUseCase;
    private final CurrentUserProvider currentUserProvider;

    public MemorizationDashboardController(
            GetMemorizationDashboardUseCase getMemorizationDashboardUseCase,
            CurrentUserProvider currentUserProvider
    ) {
        this.getMemorizationDashboardUseCase = getMemorizationDashboardUseCase;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public DashboardResponse getDashboard() {
        return DashboardResponse.from(
                getMemorizationDashboardUseCase.execute(
                        new StudentId(currentUserProvider.currentUserId()))
        );
    }
}
