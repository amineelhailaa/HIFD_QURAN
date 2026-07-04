package com.quranhifd.backend.quran.application.exception;

import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.SurahId;

public class QuranDataIntegrityException extends RuntimeException {

    public QuranDataIntegrityException(AyahId ayahId, SurahId surahId) {
        super(
                "Ayah " + ayahId.ayahId()
                        + " references missing surah " + surahId.surahId()
        );
    }
}
