package com.quranhifd.backend.quran.infrastructure.metadata;

import com.quranhifd.backend.quran.domain.values.SurahRank;
import com.quranhifd.backend.quran.infrastructure.out.metadata.JsonQuranMetadataProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class JsonQuranMetadataProviderTest {

    @Autowired
    private JsonQuranMetadataProvider jsonQuranMetadataProvider;

    @Test
    void returnsTheKnownAyahCountForASurah() {
        assertEquals(7, jsonQuranMetadataProvider.getMaxAyahForSurah(new SurahRank(1)));
        assertEquals(286, jsonQuranMetadataProvider.getMaxAyahForSurah(new SurahRank(2)));
    }
}
