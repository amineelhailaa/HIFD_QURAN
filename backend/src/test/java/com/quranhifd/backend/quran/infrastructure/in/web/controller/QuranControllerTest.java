package com.quranhifd.backend.quran.infrastructure.in.web.controller;

import com.quranhifd.backend.quran.application.dto.AyahDetailsResult;
import com.quranhifd.backend.quran.application.dto.AyahResult;
import com.quranhifd.backend.quran.application.dto.ReciterResult;
import com.quranhifd.backend.quran.application.dto.SurahDetailsResult;
import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;
import com.quranhifd.backend.quran.application.exception.SurahNotFoundException;
import com.quranhifd.backend.quran.application.port.in.FetchAyahAudioUrlUseCase;
import com.quranhifd.backend.quran.application.port.in.GetAyahUseCase;
import com.quranhifd.backend.quran.application.port.in.GetSurahDetailsUseCase;
import com.quranhifd.backend.quran.application.port.in.ListRecitersUseCase;
import com.quranhifd.backend.quran.application.port.in.ListSurahsUseCase;
import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import com.quranhifd.backend.quran.infrastructure.in.web.exception.QuranExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class QuranControllerTest {

    private final ListSurahsUseCase listSurahsUseCase = mock(ListSurahsUseCase.class);
    private final GetSurahDetailsUseCase getSurahDetailsUseCase = mock(GetSurahDetailsUseCase.class);
    private final GetAyahUseCase getAyahUseCase = mock(GetAyahUseCase.class);
    private final ListRecitersUseCase listRecitersUseCase = mock(ListRecitersUseCase.class);
    private final FetchAyahAudioUrlUseCase fetchAyahAudioUrlUseCase = mock(FetchAyahAudioUrlUseCase.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        QuranController controller = new QuranController(
                listSurahsUseCase,
                getSurahDetailsUseCase,
                getAyahUseCase,
                listRecitersUseCase,
                fetchAyahAudioUrlUseCase,
                "ar.alafasy"
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new QuranExceptionHandler())
                .build();
    }

    @Test
    void listSurahsReturnsPagedShape() throws Exception {
        var surah = new SurahSummaryResult(UUID.randomUUID(), 1, "Al-Fatiha", 7);
        when(listSurahsUseCase.execute(any()))
                .thenReturn(new PageImpl<>(List.of(surah), PageRequest.of(0, 12), 114));

        mockMvc.perform(get("/api/v1/quran/surahs?page=0&size=12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Al-Fatiha"))
                .andExpect(jsonPath("$.totalElements").value(114))
                .andExpect(jsonPath("$.totalPages").value(10));
    }

    @Test
    void getSurahDetailsReturnsNestedPagedAyahs() throws Exception {
        var summary = new SurahSummaryResult(UUID.randomUUID(), 2, "Al-Baqarah", 286);
        var ayah = new AyahResult(UUID.randomUUID(), summary.id(), 1, "content", 1);
        when(getSurahDetailsUseCase.execute(eq(new SurahRank(2)), any()))
                .thenReturn(new SurahDetailsResult(
                        summary,
                        new PageImpl<>(List.of(ayah), PageRequest.of(0, 10), 286)));

        mockMvc.perform(get("/api/v1/quran/surahs/2?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.surah.name").value("Al-Baqarah"))
                .andExpect(jsonPath("$.ayahs.content[0].rankInSurah").value(1))
                .andExpect(jsonPath("$.ayahs.totalElements").value(286));
    }

    @Test
    void getSurahDetailsReturns404WhenMissing() throws Exception {
        when(getSurahDetailsUseCase.execute(eq(new SurahRank(50)), any()))
                .thenThrow(new SurahNotFoundException(new SurahRank(50)));

        mockMvc.perform(get("/api/v1/quran/surahs/50"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("SURAH_NOT_FOUND"));
    }

    @Test
    void getSurahDetailsReturns400WhenRankOutOfRange() throws Exception {
        mockMvc.perform(get("/api/v1/quran/surahs/200"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    void getAyahReturnsDetails() throws Exception {
        UUID ayahId = UUID.randomUUID();
        var summary = new SurahSummaryResult(UUID.randomUUID(), 1, "Al-Fatiha", 7);
        var ayah = new AyahResult(ayahId, summary.id(), 1, "content", 1);
        when(getAyahUseCase.execute(new AyahId(ayahId)))
                .thenReturn(new AyahDetailsResult(ayah, summary));

        mockMvc.perform(get("/api/v1/quran/ayahs/" + ayahId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ayah.content").value("content"))
                .andExpect(jsonPath("$.surah.name").value("Al-Fatiha"));
    }

    @Test
    void listRecitersReturnsArray() throws Exception {
        when(listRecitersUseCase.execute())
                .thenReturn(List.of(new ReciterResult(UUID.randomUUID(), "ar.alafasy", "Mishary Alafasy")));

        mockMvc.perform(get("/api/v1/quran/reciters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].displayName").value("Mishary Alafasy"));
    }

    @Test
    void getAyahAudioResolvesDefaultReciter() throws Exception {
        UUID ayahId = UUID.randomUUID();
        UUID reciterId = UUID.randomUUID();
        when(listRecitersUseCase.execute())
                .thenReturn(List.of(new ReciterResult(reciterId, "ar.alafasy", "Mishary Alafasy")));
        when(fetchAyahAudioUrlUseCase.execute(new ReciterId(reciterId), new AyahId(ayahId)))
                .thenReturn(Optional.of(URI.create("https://cdn.example/2/255.mp3")));

        mockMvc.perform(get("/api/v1/quran/ayahs/" + ayahId + "/audio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ayahId").value(ayahId.toString()))
                .andExpect(jsonPath("$.reciterId").value(reciterId.toString()))
                .andExpect(jsonPath("$.audioUrl").value("https://cdn.example/2/255.mp3"));
    }

    @Test
    void getAyahAudioReturns404WhenNoUrl() throws Exception {
        UUID ayahId = UUID.randomUUID();
        UUID reciterId = UUID.randomUUID();
        when(listRecitersUseCase.execute())
                .thenReturn(List.of(new ReciterResult(reciterId, "ar.alafasy", "Mishary Alafasy")));
        when(fetchAyahAudioUrlUseCase.execute(new ReciterId(reciterId), new AyahId(ayahId)))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/quran/ayahs/" + ayahId + "/audio"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("AYAH_NOT_FOUND"));
    }
}
