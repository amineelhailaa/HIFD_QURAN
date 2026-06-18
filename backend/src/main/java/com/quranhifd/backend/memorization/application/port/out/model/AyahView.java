package com.quranhifd.backend.memorization.application.port.out.model;

import java.net.URI;
import java.util.Optional;

public record AyahView(String surahName, String ayahContent, Optional<URI> audioUrl) { }
