package com.quranhifd.backend.quran.infrastructure.provider;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import com.quranhifd.backend.quran.domain.values.SurahId;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class JsonQuranMetadataProvider implements QuranMetadataProvider {

    public final Map<String, Integer> SurahAyahCounts;
    JsonQuranMetadataProvider(ResourceLoader resourceLoader, ObjectMapper objectMapper) {}







    @Override
    public int getMaxAyahForSurah() {

    }
}
