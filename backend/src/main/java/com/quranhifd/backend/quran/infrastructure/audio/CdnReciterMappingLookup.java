package com.quranhifd.backend.quran.infrastructure.audio;

import com.quranhifd.backend.quran.domain.values.ReciterId;

import java.util.Optional;

public interface CdnReciterMappingLookup {
    Optional<String> findExternalReciterId(String providerCode, ReciterId reciterId);
}
