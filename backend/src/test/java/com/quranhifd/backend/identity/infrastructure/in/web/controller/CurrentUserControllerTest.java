package com.quranhifd.backend.identity.infrastructure.in.web.controller;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.identity.domain.values.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CurrentUserControllerTest {

    private final CurrentUserProvider currentUserProvider = mock(CurrentUserProvider.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        CurrentUserController controller = new CurrentUserController(currentUserProvider);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void meReturnsUserIdAndRoles() throws Exception {
        UUID userId = UUID.randomUUID();
        when(currentUserProvider.currentUser())
                .thenReturn(new AuthenticatedUser(userId, Set.of("STUDENT")));

        mockMvc.perform(get("/api/v1/identity/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.roles[0]").value("STUDENT"));
    }
}
