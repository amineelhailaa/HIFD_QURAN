package com.quranhifd.backend.quran.infrastructure.in.web.controller;

import com.quranhifd.backend.quran.application.port.in.SeedQuranUseCase;
import com.quranhifd.backend.quran.application.port.in.SeedRecitersUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class QuranAdminControllerTest {

    private final SeedQuranUseCase seedQuranUseCase = mock(SeedQuranUseCase.class);
    private final SeedRecitersUseCase seedRecitersUseCase = mock(SeedRecitersUseCase.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        QuranAdminController controller = new QuranAdminController(seedQuranUseCase, seedRecitersUseCase);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void seedQuranReturns202AndInvokesUseCase() throws Exception {
        mockMvc.perform(post("/api/v1/admin/quran/seed"))
                .andExpect(status().isAccepted());

        verify(seedQuranUseCase).execute();
    }

    @Test
    void seedRecitersReturns202AndInvokesUseCase() throws Exception {
        mockMvc.perform(post("/api/v1/admin/quran/reciters/seed"))
                .andExpect(status().isAccepted());

        verify(seedRecitersUseCase).execute();
    }
}
