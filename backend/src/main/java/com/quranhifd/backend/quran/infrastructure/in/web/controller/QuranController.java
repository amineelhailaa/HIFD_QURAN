package com.quranhifd.backend.quran.infrastructure.in.web.controller;

import com.quranhifd.backend.quran.application.dto.*;
import com.quranhifd.backend.quran.application.exception.AyahNotFoundException;
import com.quranhifd.backend.quran.application.port.in.*;
import com.quranhifd.backend.quran.infrastructure.in.web.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/quran")
public class QuranController {

    private final ListSurahsUseCase listSurahsUseCase;
    private final GetSurahDetailsUseCase getSurahDetailsUseCase;
    private final GetAyahUseCase getAyahUseCase;
    private final GetAyahByReferenceUseCase getAyahByReferenceUseCase;
    private final ListAyahsByPageUseCase listAyahsByPageUseCase;
    private final SearchAyahsUseCase searchAyahsUseCase;
    private final ListRecitersUseCase listRecitersUseCase;
    private final ListAudioProvidersUseCase listAudioProvidersUseCase;
    private final FetchAyahAudioUrlUseCase fetchAyahAudioUrlUseCase;
    private final String defaultReciterName;

    public QuranController(
            ListSurahsUseCase listSurahsUseCase,
            GetSurahDetailsUseCase getSurahDetailsUseCase,
            GetAyahUseCase getAyahUseCase,
            GetAyahByReferenceUseCase getAyahByReferenceUseCase,
            ListAyahsByPageUseCase listAyahsByPageUseCase,
            SearchAyahsUseCase searchAyahsUseCase,
            ListRecitersUseCase listRecitersUseCase,
            ListAudioProvidersUseCase listAudioProvidersUseCase,
            FetchAyahAudioUrlUseCase fetchAyahAudioUrlUseCase,
            @Value("${audio.default-reciter}") String defaultReciterName
    ) {
        this.listSurahsUseCase = listSurahsUseCase;
        this.getSurahDetailsUseCase = getSurahDetailsUseCase;
        this.getAyahUseCase = getAyahUseCase;
        this.getAyahByReferenceUseCase = getAyahByReferenceUseCase;
        this.listAyahsByPageUseCase = listAyahsByPageUseCase;
        this.searchAyahsUseCase = searchAyahsUseCase;
        this.listRecitersUseCase = listRecitersUseCase;
        this.listAudioProvidersUseCase = listAudioProvidersUseCase;
        this.fetchAyahAudioUrlUseCase = fetchAyahAudioUrlUseCase;
        this.defaultReciterName = defaultReciterName;
    }

    @GetMapping("/surahs")
    public PagedResponse<SurahSummaryResponse> listSurahs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return PagedResponse.from(
                listSurahsUseCase.execute(pageable(page, size)).map(SurahSummaryResponse::from)
        );
    }

    @GetMapping("/surahs/{surahRank}")
    public SurahDetailsResponse getSurahDetails(
            @PathVariable int surahRank,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return SurahDetailsResponse.from(
                getSurahDetailsUseCase.execute(surahRank, pageable(page, size))
        );
    }

    @GetMapping("/ayahs/{ayahId}")
    public AyahDetailsResponse getAyah(@PathVariable UUID ayahId) {
        return AyahDetailsResponse.from(getAyahUseCase.execute(ayahId));
    }

    @GetMapping("/surahs/{surahRank}/ayahs/{ayahRank}")
    public AyahDetailsResponse getAyahByReference(
            @PathVariable int surahRank,
            @PathVariable int ayahRank
    ) {
        return AyahDetailsResponse.from(getAyahByReferenceUseCase.execute(surahRank, ayahRank));
    }

    @GetMapping("/pages/{pageNumber}/ayahs")
    public List<AyahResponse> listAyahsByPage(@PathVariable int pageNumber) {
        return listAyahsByPageUseCase.execute(pageNumber)
                .stream()
                .map(AyahResponse::from)
                .toList();
    }

    @GetMapping("/search")
    public PagedResponse<AyahResponse> searchAyahs(
            @RequestParam String q,
            @RequestParam(required = false) Integer surahRank,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return PagedResponse.from(
                searchAyahsUseCase.execute(q, surahRank, page, size).map(AyahResponse::from)
        );
    }

    @GetMapping("/reciters")
    public List<ReciterResponse> listReciters() {
        return listRecitersUseCase.execute()
                .stream()
                .map(ReciterResponse::from)
                .toList();
    }

    @GetMapping("/audio/providers")
    public List<AudioProviderResponse> listAudioProviders() {
        return listAudioProvidersUseCase.execute()
                .stream()
                .map(AudioProviderResponse::from)
                .toList();
    }

    @GetMapping("/ayahs/{ayahId}/audio")
    public AyahAudioUrlResponse getAyahAudio(@PathVariable UUID ayahId) {
        UUID defaultReciterId = resolveDefaultReciterId();
        URI audioUrl = fetchAyahAudioUrlUseCase.execute(defaultReciterId, ayahId)
                .orElseThrow(() -> new AyahNotFoundException(ayahId)); // This will break because exception expects AyahId, let's fix the exception
        return new AyahAudioUrlResponse(ayahId, defaultReciterId, audioUrl);
    }

    private UUID resolveDefaultReciterId() {
        return listRecitersUseCase.execute()
                .stream()
                .filter(reciter -> reciter.name().equals(defaultReciterName))
                .map(ReciterResult::id)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Configured default reciter not found: " + defaultReciterName));
    }

    private Pageable pageable(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("page must not be negative");
        }
        if (size < 1) {
            throw new IllegalArgumentException("size must be positive");
        }
        return PageRequest.of(page, size);
    }
}