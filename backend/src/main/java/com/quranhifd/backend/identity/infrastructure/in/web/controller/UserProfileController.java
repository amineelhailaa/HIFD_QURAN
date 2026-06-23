package com.quranhifd.backend.identity.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.identity.application.port.in.GetCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.application.port.in.SyncCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.application.port.in.UpdateCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.SyncUserProfileRequest;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.UpdateUserProfileRequest;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.UserProfileResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<UserProfileResponse> getProfile() {
        UUID userId = currentUserProvider.currentUserId();
        return ResponseEntity.ok(UserProfileResponse.from(getUseCase.execute(userId)));
    }

    @PatchMapping("/profile")
    public ResponseEntity<UserProfileResponse> updateProfile(@RequestBody UpdateUserProfileRequest request) {
        UUID userId = currentUserProvider.currentUserId();
        return ResponseEntity.ok(UserProfileResponse.from(updateUseCase.execute(
                userId,
                request.displayName(),
                request.preferredReciterId(),
                request.language()
        )));
    }
}