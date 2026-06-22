package com.quranhifd.backend.quran.infrastructure.in.web.controller;

import com.quranhifd.backend.quran.application.dto.AyahDetailsResult;
import com.quranhifd.backend.quran.application.dto.AyahResult;
import com.quranhifd.backend.quran.application.dto.ReciterResult;
import com.quranhifd.backend.quran.application.dto.SurahDetailsResult;
import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;
import com.quranhifd.backend.quran.application.exception.AyahNotFoundException;
import com.quranhifd.backend.quran.application.exception.SurahNotFoundException;
import com.quranhifd.backend.quran.application.port.in.FetchAyahAudioUrlUseCase;
import com.quranhifd.backend.quran.application.port.in.GetAyahByReferenceUseCase;
import com.quranhifd.backend.quran.application.port.in.GetAyahUseCase;
import com.quranhifd.backend.quran.application.port.in.GetSurahDetailsUseCase;
import com.quranhifd.backend.quran.application.port.in.ListAudioProvidersUseCase;
import com.quranhifd.backend.quran.application.port.in.ListAyahsByPageUseCase;
import com.quranhifd.backend.quran.application.port.in.ListRecitersUseCase;
import com.quranhifd.backend.quran.application.port.in.ListSurahsUseCase;
import com.quranhifd.backend.quran.application.port.in.SearchAyahsUseCase;
import com.quranhifd.backend.quran.domain.values.*;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class QuranControllerTest {

    private final ListSurahsUseCase listSurahsUseCase = mock(ListSurahsUseCase.class);
    private final GetSurahDetailsUseCase getSurahDetailsUseCase = mock(GetSurahDetailsUseCase.class);
    private final GetAyahUseCase getAyahUseCase = mock(GetAyahUseCase.class);
    private final GetAyahByReferenceUseCase getAyahByReferenceUseCase = mock(GetAyahByReferenceUseCase.class);
    private final ListAyahsByPageUseCase listAyahsByPageUseCase = mock(ListAyahsByPageUseCase.class);
    private final SearchAyahsUseCase searchAyahsUseCase = mock(SearchAyahsUseCase.class);
    private final ListRecitersUseCase listRecitersUseCase = mock(ListRecitersUseCase.class);
    private final ListAudioProvidersUseCase listAudioProvidersUseCase = mock(ListAudioProvidersUseCase.class);
    private final FetchAyahAudioUrlUseCase fetchAyahAudioUrlUseCase = mock(FetchAyahAudioUrlUseCase.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        QuranController controller = new QuranController(
                listSurahsUseCase,
                getSurahDetailsUseCase,
                getAyahUseCase,
                getAyahByReferenceUseCase,
                listAyahsByPageUseCase,
                searchAyahsUseCase,
                listRecitersUseCase,
                listAudioProvidersUseCase,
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

    @Test
    void getAyahByReferenceReturnsDetails() throws Exception {
        var summary = new SurahSummaryResult(UUID.randomUUID(), 2, "Al-Baqarah", 286);
        var ayah = new AyahResult(UUID.randomUUID(), summary.id(), 255, "content", 42);
        when(getAyahByReferenceUseCase.execute(new SurahRank(2), new AyahRankInSurah(255)))
                .thenReturn(new AyahDetailsResult(ayah, summary));

        mockMvc.perform(get("/api/v1/quran/surahs/2/ayahs/255"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ayah.rankInSurah").value(255))
                .andExpect(jsonPath("$.surah.name").value("Al-Baqarah"));
    }

    @Test
    void getAyahByReferenceReturns404WhenMissing() throws Exception {
        when(getAyahByReferenceUseCase.execute(new SurahRank(2), new AyahRankInSurah(300)))
                .thenThrow(new AyahNotFoundException(new SurahRank(2), new AyahRankInSurah(300)));

        mockMvc.perform(get("/api/v1/quran/surahs/2/ayahs/300"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("AYAH_NOT_FOUND"));
    }

    @Test
    void getAyahByReferenceReturns400WhenSurahRankOutOfRange() throws Exception {
        mockMvc.perform(get("/api/v1/quran/surahs/200/ayahs/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    void listAyahsByPageReturnsArray() throws Exception {
        var ayah = new AyahResult(UUID.randomUUID(), UUID.randomUUID(), 1, "content", 1);
        when(listAyahsByPageUseCase.execute(new PageNumber(1)))
                .thenReturn(List.of(ayah));

        mockMvc.perform(get("/api/v1/quran/pages/1/ayahs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].pageNumber").value(1));
    }

    @Test
    void listAyahsByPageReturns400WhenPageOutOfRange() throws Exception {
        mockMvc.perform(get("/api/v1/quran/pages/700/ayahs"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    void searchAyahsReturnsPagedShape() throws Exception {
        var ayah = new AyahResult(UUID.randomUUID(), UUID.randomUUID(), 1, "the noble content", 1);
        when(searchAyahsUseCase.execute(eq("noble"), isNull(), eq(0), eq(10)))
                .thenReturn(new PageImpl<>(List.of(ayah), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/v1/quran/search?q=noble"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].content").value("the noble content"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void searchAyahsFiltersBySurahRank() throws Exception {
        var ayah = new AyahResult(UUID.randomUUID(), UUID.randomUUID(), 5, "content", 1);
        when(searchAyahsUseCase.execute(eq("noble"), eq(2), eq(0), eq(10)))
                .thenReturn(new PageImpl<>(List.of(ayah), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/v1/quran/search?q=noble&surahRank=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].rankInSurah").value(5));
    }

    @Test
    void searchAyahsReturns400WhenQueryBlank() throws Exception {
        when(searchAyahsUseCase.execute(any(), any(), anyInt(), anyInt()))
                .thenThrow(new IllegalArgumentException("search query must not be blank"));

        mockMvc.perform(get("/api/v1/quran/search?q=%20"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }
}
