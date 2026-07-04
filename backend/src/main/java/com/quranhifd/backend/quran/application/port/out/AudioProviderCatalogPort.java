package com.quranhifd.backend.quran.application.port.out;

import com.quranhifd.backend.quran.application.dto.AudioProviderResult;

import java.util.List;

public interface AudioProviderCatalogPort {
    List<AudioProviderResult> listProviders();
}
