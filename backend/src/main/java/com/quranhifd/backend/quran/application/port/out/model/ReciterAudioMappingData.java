package com.quranhifd.backend.quran.application.port.out.model;

import com.quranhifd.backend.quran.domain.values.ReciterId;

public record ReciterAudioMappingData(
        ReciterId reciterId,
        String providerCode,
        String externalReciterId,
        int bitrate
) {
}
