package com.quranhifd.backend.quran.infrastructure.in.web.controller;

import com.quranhifd.backend.quran.application.dto.AyahDetailsResult;
import com.quranhifd.backend.quran.application.dto.ReciterResult;
import com.quranhifd.backend.quran.application.dto.SurahSummaryResult;
import com.quranhifd.backend.quran.application.exception.AyahNotFoundException;
import com.quranhifd.backend.quran.application.port.in.FetchAyahAudioUrlUseCase;
import com.quranhifd.backend.quran.application.port.in.GetAyahUseCase;
import com.quranhifd.backend.quran.application.port.in.GetSurahDetailsUseCase;
import com.quranhifd.backend.quran.application.port.in.ListRecitersUseCase;
import com.quranhifd.backend.quran.application.port.in.ListSurahsUseCase;
import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import com.quranhifd.backend.quran.infrastructure.in.web.dto.AyahAudioUrlResponse;
import com.quranhifd.backend.quran.infrastructure.in.web.dto.PagedResponse;
import com.quranhifd.backend.quran.infrastructure.in.web.dto.SurahDetailsResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/quran")
public class QuranController {

    private final ListSurahsUseCase listSurahsUseCase;
    private final GetSurahDetailsUseCase getSurahDetailsUseCase;
    private final GetAyahUseCase getAyahUseCase;
    private final ListRecitersUseCase listRecitersUseCase;
    private final FetchAyahAudioUrlUseCase fetchAyahAudioUrlUseCase;
    private final String defaultReciterName;

    public QuranController(
            ListSurahsUseCase listSurahsUseCase,
            GetSurahDetailsUseCase getSurahDetailsUseCase,
            GetAyahUseCase getAyahUseCase,
            ListRecitersUseCase listRecitersUseCase,
            FetchAyahAudioUrlUseCase fetchAyahAudioUrlUseCase,
            @Value("${audio.default-reciter}") String defaultReciterName
    ) {
        this.listSurahsUseCase = listSurahsUseCase;
        this.getSurahDetailsUseCase = getSurahDetailsUseCase;
        this.getAyahUseCase = getAyahUseCase;
        this.listRecitersUseCase = listRecitersUseCase;
        this.fetchAyahAudioUrlUseCase = fetchAyahAudioUrlUseCase;
        this.defaultReciterName = defaultReciterName;
    }

    @GetMapping("/surahs")
    public PagedResponse<SurahSummaryResult> listSurahs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return PagedResponse.from(listSurahsUseCase.execute(pageable(page, size)));
    }

    @GetMapping("/surahs/{surahRank}")
    public SurahDetailsResponse getSurahDetails(
            @PathVariable int surahRank,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return SurahDetailsResponse.from(
                getSurahDetailsUseCase.execute(new SurahRank(surahRank), pageable(page, size))
        );
    }

    @GetMapping("/ayahs/{ayahId}")
    public AyahDetailsResult getAyah(@PathVariable UUID ayahId) {
        return getAyahUseCase.execute(new AyahId(ayahId));
    }

    @GetMapping("/reciters")
    public List<ReciterResult> listReciters() {
        return listRecitersUseCase.execute();
    }

    @GetMapping("/ayahs/{ayahId}/audio")
    public AyahAudioUrlResponse getAyahAudio(@PathVariable UUID ayahId) {
        ReciterId defaultReciterId = resolveDefaultReciterId();
        AyahId id = new AyahId(ayahId);
        URI audioUrl = fetchAyahAudioUrlUseCase.execute(defaultReciterId, id)
                .orElseThrow(() -> new AyahNotFoundException(id));
        return new AyahAudioUrlResponse(ayahId, defaultReciterId.reciterId(), audioUrl);
    }

    private ReciterId resolveDefaultReciterId() {
        UUID reciterId = listRecitersUseCase.execute()
                .stream()
                .filter(reciter -> reciter.name().equals(defaultReciterName))
                .map(ReciterResult::id)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Configured default reciter not found: " + defaultReciterName));
        return new ReciterId(reciterId);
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
