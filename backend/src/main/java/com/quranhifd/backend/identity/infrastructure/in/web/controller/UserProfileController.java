package com.quranhifd.backend.identity.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.dto.UserProfileResult;
import com.quranhifd.backend.identity.application.port.in.CurrentUserProvider;
import com.quranhifd.backend.identity.application.port.in.GetCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.application.port.in.SyncCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.application.port.in.UpdateCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.SyncUserProfileRequest;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.UpdateUserProfileRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/identity/me")
public class UserProfileController {

    private final SyncCurrentUserProfileUseCase syncUseCase;
    private final GetCurrentUserProfileUseCase getUseCase;
    private final UpdateCurrentUserProfileUseCase updateUseCase;
    private final CurrentUserProvider currentUserProvider;

    public UserProfileController(
            SyncCurrentUserProfileUseCase syncUseCase,
            GetCurrentUserProfileUseCase getUseCase,
            UpdateCurrentUserProfileUseCase updateUseCase,
            CurrentUserProvider currentUserProvider) {
        this.syncUseCase = syncUseCase;
        this.getUseCase = getUseCase;
        this.updateUseCase = updateUseCase;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping("/sync")
    public ResponseEntity<Void> sync(@RequestBody SyncUserProfileRequest request) {
        UUID userId = currentUserProvider.currentUserId();
        syncUseCase.execute(userId, request.displayName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResult> getProfile() {
        UUID userId = currentUserProvider.currentUserId();
        return ResponseEntity.ok(getUseCase.execute(userId));
    }

    @PatchMapping("/profile")
    public ResponseEntity<UserProfileResult> updateProfile(@RequestBody UpdateUserProfileRequest request) {
        UUID userId = currentUserProvider.currentUserId();
        return ResponseEntity.ok(updateUseCase.execute(
                userId,
                request.displayName(),
                request.preferredReciterId(),
                request.language()
        ));
    }
}
