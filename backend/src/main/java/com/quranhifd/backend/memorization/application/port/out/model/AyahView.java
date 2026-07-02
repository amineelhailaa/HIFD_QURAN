package com.quranhifd.backend.memorization.application.port.out.model;

import java.net.URI;
import java.util.Optional;

public record AyahView(
        int surahRank,
        int ayahRankInSurah,
        String surahName,
        String ayahContent,
        Optional<URI> audioUrl
) { }
