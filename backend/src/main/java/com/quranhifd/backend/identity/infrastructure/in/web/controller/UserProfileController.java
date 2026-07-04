package com.quranhifd.backend.identity.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.identity.application.port.in.GetCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.application.port.in.CompleteCurrentUserSignupRoleUseCase;
import com.quranhifd.backend.identity.application.port.in.SyncCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.application.port.in.UpdateCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.SyncUserProfileRequest;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.UpdateUserProfileRequest;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.UserProfileResponse;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/identity/me")
@Tag(name = "User Profile", description = "API for managing the current user's profile information.")
@SecurityRequirement(name = "bearerAuth")
public class UserProfileController {

    private final SyncCurrentUserProfileUseCase syncUseCase;
    private final CompleteCurrentUserSignupRoleUseCase completeSignupRoleUseCase;
    private final GetCurrentUserProfileUseCase getUseCase;
    private final UpdateCurrentUserProfileUseCase updateUseCase;
    private final CurrentUserProvider currentUserProvider;

    public UserProfileController(
            SyncCurrentUserProfileUseCase syncUseCase,
            CompleteCurrentUserSignupRoleUseCase completeSignupRoleUseCase,
            GetCurrentUserProfileUseCase getUseCase,
            UpdateCurrentUserProfileUseCase updateUseCase,
            CurrentUserProvider currentUserProvider) {
        this.syncUseCase = syncUseCase;
        this.completeSignupRoleUseCase = completeSignupRoleUseCase;
        this.getUseCase = getUseCase;
        this.updateUseCase = updateUseCase;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping("/sync")
    @Operation(summary = "Sync user profile", description = "Syncs or initializes the local database profile with user info from Keycloak (e.g. displayName).")
    @ApiResponse(responseCode = "204", description = "Profile synchronized successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid request body.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized - Bearer token is missing or invalid.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<Void> sync(@RequestBody SyncUserProfileRequest request) {
        UUID userId = currentUserProvider.currentUserId();
        syncUseCase.execute(userId, request.displayName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/signup-role")
    @Operation(summary = "Complete signup role", description = "Assigns the initial self-service Keycloak role from the accountType selected on the Keycloak registration page. The selected role cannot be changed by calling this endpoint again.")
    @ApiResponse(responseCode = "204", description = "Signup role selected successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid role.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized - Bearer token is missing or invalid.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Signup role already selected.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<Void> completeSignupRole() {
        completeSignupRoleUseCase.execute(currentUserProvider.currentUser());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profile")
    @Operation(summary = "Get user profile details", description = "Retrieves the detailed profile information of the currently authenticated user.")
    @ApiResponse(responseCode = "200", description = "User profile retrieved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized - Bearer token is missing or invalid.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Profile not found (needs synchronization).", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public ResponseEntity<UserProfileResponse> getProfile() {
        UUID userId = currentUserProvider.currentUserId();
        return ResponseEntity.ok(UserProfileResponse.from(getUseCase.execute(userId)));
    }

    @PatchMapping("/profile")
    @Operation(summary = "Update user profile", description = "Allows updating partial details of the user profile, such as display name, language preference, and default reciter.")
    @ApiResponse(responseCode = "200", description = "Profile updated successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid request parameters or body.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized - Bearer token is missing or invalid.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Profile not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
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
