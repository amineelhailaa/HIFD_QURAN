package com.quranhifd.backend.quran.infrastructure.metadata;

import com.quranhifd.backend.quran.domain.values.SurahRank;
import com.quranhifd.backend.quran.infrastructure.out.metadata.JsonQuranMetadataProvider;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonQuranMetadataProviderTest {

    private final JsonQuranMetadataProvider jsonQuranMetadataProvider =
            new JsonQuranMetadataProvider(new DefaultResourceLoader(), new ObjectMapper());

    @Test
    void returnsTheKnownAyahCountForASurah() {
        assertEquals(7, jsonQuranMetadataProvider.getMaxAyahForSurah(new SurahRank(1)));
        assertEquals(286, jsonQuranMetadataProvider.getMaxAyahForSurah(new SurahRank(2)));
    }
}
