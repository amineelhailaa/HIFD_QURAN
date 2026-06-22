package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.port.out.model.AyahView;

import java.net.URI;

public record AyahViewResponse(String surahName, String ayahContent, String audioUrl) {
    public static AyahViewResponse from(AyahView view) {
        return new AyahViewResponse(
                view.surahName(),
                view.ayahContent(),
                view.audioUrl().map(URI::toString).orElse(null)
        );
    }
}
