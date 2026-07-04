package com.quranhifd.backend.quran.infrastructure.in.web.controller;

import com.quranhifd.backend.quran.application.dto.*;
import com.quranhifd.backend.quran.application.exception.AyahNotFoundException;
import com.quranhifd.backend.quran.application.port.in.*;
import com.quranhifd.backend.quran.infrastructure.in.web.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/quran")
@Tag(name = "Quran Data API",
        description = """
                Endpoints for retrieving Quranic text data, including Surahs, Ayahs, Reciters, and audio providers.
                """)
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
    @Operation(summary = "List Surahs", description = "List all Surahs with pagination.")
    @ApiResponse(responseCode = "200", description = "Surahs retrieved successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid page parameters.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public PagedResponse<SurahSummaryResponse> listSurahs(
            @RequestParam(defaultValue = "0") @Parameter(description = "Zero-based page index", example = "0") int page,
            @RequestParam(defaultValue = "12") @Parameter(description = "Number of records per page", example = "12") int size
    ) {
        return PagedResponse.from(
                listSurahsUseCase.execute(pageable(page, size)).map(SurahSummaryResponse::from)
        );
    }

    @GetMapping("/surahs/{surahRank}")
    @Operation(summary = "Get Surah details", description = "Get detailed information about a specific Surah by its rank, including a paginated list of its Ayahs.")
    @ApiResponse(responseCode = "200", description = "Surah details retrieved successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid page parameters.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Surah not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public SurahDetailsResponse getSurahDetails(
            @PathVariable @Parameter(description = "The rank/number of the Surah (1 to 114)", example = "1") int surahRank,
            @RequestParam(defaultValue = "0") @Parameter(description = "Zero-based page index for Ayahs", example = "0") int page,
            @RequestParam(defaultValue = "10") @Parameter(description = "Number of Ayahs per page", example = "10") int size
    ) {
        return SurahDetailsResponse.from(
                getSurahDetailsUseCase.execute(surahRank, pageable(page, size))
        );
    }

    @GetMapping("/ayahs/{ayahId}")
    @Operation(summary = "Get Ayah by ID", description = "Get detailed information about a specific Ayah by its unique UUID.")
    @ApiResponse(responseCode = "200", description = "Ayah details retrieved successfully.")
    @ApiResponse(responseCode = "404", description = "Ayah not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public AyahDetailsResponse getAyah(
            @PathVariable @Parameter(description = "The UUID of the Ayah", example = "123e4567-e89b-12d3-a456-426614174000") UUID ayahId
    ) {
        return AyahDetailsResponse.from(getAyahUseCase.execute(ayahId));
    }

    @GetMapping("/surahs/{surahRank}/ayahs/{ayahRank}")
    @Operation(summary = "Get Ayah by reference", description = "Get detailed information about an Ayah by its Surah rank and Ayah rank within that Surah.")
    @ApiResponse(responseCode = "200", description = "Ayah details retrieved successfully.")
    @ApiResponse(responseCode = "404", description = "Surah or Ayah not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public AyahDetailsResponse getAyahByReference(
            @PathVariable @Parameter(description = "The rank of the Surah (1 to 114)", example = "1") int surahRank,
            @PathVariable @Parameter(description = "The rank of the Ayah within the Surah", example = "1") int ayahRank
    ) {
        return AyahDetailsResponse.from(getAyahByReferenceUseCase.execute(surahRank, ayahRank));
    }

    @GetMapping("/pages/{pageNumber}/ayahs")
    @Operation(summary = "List Ayahs by Mushaf page", description = "Retrieve all Ayahs located on a specific page of the standard Mushaf (1 to 604).")
    @ApiResponse(responseCode = "200", description = "Ayahs retrieved successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid page number.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public List<AyahResponse> listAyahsByPage(
            @PathVariable @Parameter(description = "Mushaf page number (1 to 604)", example = "1") int pageNumber
    ) {
        return listAyahsByPageUseCase.execute(pageNumber)
                .stream()
                .map(AyahResponse::from)
                .toList();
    }

    @GetMapping("/search")
    @Operation(summary = "Search Ayahs", description = "Search Ayahs by text content with optional filtering by Surah and pagination.")
    @ApiResponse(responseCode = "200", description = "Search results retrieved successfully.")
    @ApiResponse(responseCode = "400", description = "Invalid parameters.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public PagedResponse<AyahResponse> searchAyahs(
            @RequestParam @Parameter(description = "Arabic text query to search for", example = "الحمد") String q,
            @RequestParam(required = false) @Parameter(description = "Optional Surah rank to filter results", example = "1") Integer surahRank,
            @RequestParam(defaultValue = "0") @Parameter(description = "Zero-based page index", example = "0") int page,
            @RequestParam(defaultValue = "10") @Parameter(description = "Number of results per page", example = "10") int size
    ) {
        return PagedResponse.from(
                searchAyahsUseCase.execute(q, surahRank, page, size).map(AyahResponse::from)
        );
    }

    @GetMapping("/reciters")
    @Operation(summary = "List Reciters", description = "Retrieve a list of all available Quran reciters.")
    @ApiResponse(responseCode = "200", description = "Reciters retrieved successfully.")
    public List<ReciterResponse> listReciters() {
        return listRecitersUseCase.execute()
                .stream()
                .map(ReciterResponse::from)
                .toList();
    }

    @GetMapping("/audio/providers")
    @Operation(summary = "List Audio Providers", description = "Retrieve a list of all supported audio providers.")
    @ApiResponse(responseCode = "200", description = "Audio providers retrieved successfully.")
    public List<AudioProviderResponse> listAudioProviders() {
        return listAudioProvidersUseCase.execute()
                .stream()
                .map(AudioProviderResponse::from)
                .toList();
    }

    @GetMapping("/ayahs/{ayahId}/audio")
    @Operation(summary = "Get Ayah audio URL", description = "Get the audio playback URL for a specific Ayah using the default reciter.")
    @ApiResponse(responseCode = "200", description = "Audio URL retrieved successfully.")
    @ApiResponse(responseCode = "404", description = "Ayah not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public AyahAudioUrlResponse getAyahAudio(
            @PathVariable @Parameter(description = "The UUID of the Ayah", example = "123e4567-e89b-12d3-a456-426614174000") UUID ayahId
    ) {
        UUID defaultReciterId = resolveDefaultReciterId();
        URI audioUrl = fetchAyahAudioUrlUseCase.execute(defaultReciterId, ayahId)
                .orElseThrow(() -> new AyahNotFoundException(ayahId));
        return new AyahAudioUrlResponse(ayahId, defaultReciterId, audioUrl);
    }

    @GetMapping("/reciters/{reciterId}/ayahs/{ayahId}/audio")
    @Operation(summary = "Get reciter Ayah audio URL", description = "Get the audio playback URL for a specific Ayah using the selected reciter.")
    @ApiResponse(responseCode = "200", description = "Audio URL retrieved successfully.")
    @ApiResponse(responseCode = "404", description = "Ayah or reciter audio not found.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    public AyahAudioUrlResponse getReciterAyahAudio(
            @PathVariable @Parameter(description = "The UUID of the reciter", example = "987f6543-e89b-12d3-a456-426614174000") UUID reciterId,
            @PathVariable @Parameter(description = "The UUID of the Ayah", example = "123e4567-e89b-12d3-a456-426614174000") UUID ayahId
    ) {
        URI audioUrl = fetchAyahAudioUrlUseCase.execute(reciterId, ayahId)
                .orElseThrow(() -> new AyahNotFoundException(ayahId));
        return new AyahAudioUrlResponse(ayahId, reciterId, audioUrl);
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
