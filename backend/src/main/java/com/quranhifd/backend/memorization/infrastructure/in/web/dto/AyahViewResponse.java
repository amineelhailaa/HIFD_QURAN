package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.port.out.model.AyahView;

import java.net.URI;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Detailed view of an Ayah including content and audio stream URL")
public record AyahViewResponse(
        @Schema(description = "Rank of the Surah in the Mushaf", example = "1")
        int surahRank,

        @Schema(description = "Rank of this Ayah within its Surah", example = "1")
        int ayahRankInSurah,

        @Schema(description = "Transliterated name of the Surah this Ayah belongs to", example = "Al-Fatihah")
        String surahName,

        @Schema(description = "Arabic text content of the Ayah", example = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ")
        String ayahContent,

        @Schema(description = "Direct playback URL to the audio stream (null if not available)", example = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/2.mp3", nullable = true)
        String audioUrl
) {
    public static AyahViewResponse from(AyahView view) {
        return new AyahViewResponse(
                view.surahRank(),
                view.ayahRankInSurah(),
                view.surahName(),
                view.ayahContent(),
                view.audioUrl().map(URI::toString).orElse(null)
        );
    }
}
