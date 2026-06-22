package com.quranhifd.backend.memorization.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.in.CurrentUserProvider;
import com.quranhifd.backend.memorization.application.dto.StreakResult;
import com.quranhifd.backend.memorization.application.port.in.query.GetStreakHistoryUseCase;
import com.quranhifd.backend.memorization.application.port.in.query.GetStudentStreakUseCase;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/memorization/streak")
public class MemorizationStreakController {

    private final GetStudentStreakUseCase getStudentStreakUseCase;
    private final GetStreakHistoryUseCase getStreakHistoryUseCase;
    private final CurrentUserProvider currentUserProvider;

    public MemorizationStreakController(
            GetStudentStreakUseCase getStudentStreakUseCase,
            GetStreakHistoryUseCase getStreakHistoryUseCase,
            CurrentUserProvider currentUserProvider
    ) {
        this.getStudentStreakUseCase = getStudentStreakUseCase;
        this.getStreakHistoryUseCase = getStreakHistoryUseCase;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public StreakResult getStreak() {
        return getStudentStreakUseCase.execute(currentStudentId());
    }

    @GetMapping("/history")
    public List<LocalDate> getStreakHistory(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to
    ) {
        return getStreakHistoryUseCase.execute(currentStudentId(), from, to);
    }

    private StudentId currentStudentId() {
        return new StudentId(currentUserProvider.currentUserId());
    }
}
