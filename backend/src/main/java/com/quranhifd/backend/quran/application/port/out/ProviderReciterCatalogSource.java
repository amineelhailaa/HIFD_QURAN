package com.quranhifd.backend.quran.application.port.out;

import com.quranhifd.backend.quran.application.port.out.model.ProviderReciterSeedData;

import java.util.List;

public interface ProviderReciterCatalogSource {
    List<ProviderReciterSeedData> fetchProviderReciters();
}
