package com.quranhifd.backend.identity.infrastructure.in.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quranhifd.backend.identity.application.dto.UserProfileResult;
import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.identity.domain.values.AuthenticatedUser;
import com.quranhifd.backend.identity.domain.exception.UserProfileNotFoundException;
import com.quranhifd.backend.identity.application.port.in.GetCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.application.port.in.CompleteCurrentUserSignupRoleUseCase;
import com.quranhifd.backend.identity.application.port.in.SyncCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.application.port.in.UpdateCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.SyncUserProfileRequest;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.UpdateUserProfileRequest;
import com.quranhifd.backend.identity.infrastructure.in.web.exception.IdentityExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserProfileControllerTest {

    private final SyncCurrentUserProfileUseCase syncUseCase = mock(SyncCurrentUserProfileUseCase.class);
    private final CompleteCurrentUserSignupRoleUseCase completeSignupRoleUseCase = mock(CompleteCurrentUserSignupRoleUseCase.class);
    private final GetCurrentUserProfileUseCase getUseCase = mock(GetCurrentUserProfileUseCase.class);
    private final UpdateCurrentUserProfileUseCase updateUseCase = mock(UpdateCurrentUserProfileUseCase.class);
    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockMvc mockMvc;

    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        when(currentUserProvider.currentUserId()).thenReturn(userId);
        UserProfileController controller = new UserProfileController(
                syncUseCase, completeSignupRoleUseCase, getUseCase, updateUseCase, currentUserProvider
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new IdentityExceptionHandler())
                .build();
    }

    @Test
    void completeSignupRoleReturns204() throws Exception {
        AuthenticatedUser user = new AuthenticatedUser(userId, Set.of());
        when(currentUserProvider.currentUser()).thenReturn(user);

        mockMvc.perform(post("/api/v1/identity/me/signup-role"))
                .andExpect(status().isNoContent());

        verify(completeSignupRoleUseCase).execute(user);
    }

    @Test
    void syncReturns204() throws Exception {
        SyncUserProfileRequest request = new SyncUserProfileRequest("John Doe");
        doNothing().when(syncUseCase).execute(userId, "John Doe");

        mockMvc.perform(post("/api/v1/identity/me/sync")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());
    }

    @Test
    void getProfileReturns200() throws Exception {
        UserProfileResult result = new UserProfileResult(userId, "John Doe", null, "en");
        when(getUseCase.execute(userId)).thenReturn(result);

        mockMvc.perform(get("/api/v1/identity/me/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.displayName").value("John Doe"));
    }

    @Test
    void updateProfileReturns200() throws Exception {
        UpdateUserProfileRequest request = new UpdateUserProfileRequest("Jane Doe", null, "fr");
        UserProfileResult result = new UserProfileResult(userId, "Jane Doe", null, "fr");
        when(updateUseCase.execute(eq(userId), eq("Jane Doe"), any(), eq("fr"))).thenReturn(result);

        mockMvc.perform(patch("/api/v1/identity/me/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Jane Doe"))
                .andExpect(jsonPath("$.language").value("fr"));
    }

    @Test
    void getProfileReturns404WhenNotFound() throws Exception {
        when(getUseCase.execute(userId)).thenThrow(new UserProfileNotFoundException(userId));

        mockMvc.perform(get("/api/v1/identity/me/profile"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("USER_PROFILE_NOT_FOUND"));
    }
}
