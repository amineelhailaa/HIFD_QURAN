package com.quranhifd.backend.quran.application.exception;

import com.quranhifd.backend.quran.domain.values.AyahId;

public class AyahNotFoundException extends RuntimeException {

    public AyahNotFoundException(AyahId ayahId) {
        super("Ayah not found: " + ayahId.ayahId());
    }
}
