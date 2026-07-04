package com.quranhifd.backend.identity.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.identity.domain.values.AuthenticatedUser;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.ApiErrorResponse;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.CurrentUserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/identity")
@Tag(name = "Identity", description = "API for managing user identity and roles.")
@SecurityRequirement(name = "bearerAuth")
public class CurrentUserController {

    private final CurrentUserProvider currentUserProvider;

    public CurrentUserController(CurrentUserProvider currentUserProvider) {
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user info", description = "Retrieves details of the currently authenticated user, including their sub/UUID and extracted roles.")
    @ApiResponse(responseCode = "200", description = "User information retrieved successfully.")
    @ApiResponse(responseCode = "401", description = "Unauthorized - Bearer token is missing or invalid.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public CurrentUserResponse me() {
        @SuppressWarnings("unused")
        AuthenticatedUser user = currentUserProvider.currentUser();
        return new CurrentUserResponse(user.id(), user.roles());
    }
}
