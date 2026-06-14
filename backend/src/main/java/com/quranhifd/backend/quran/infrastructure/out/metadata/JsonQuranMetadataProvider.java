package com.quranhifd.backend.quran.infrastructure.out.metadata;
import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Objects;

@Component
public class JsonQuranMetadataProvider implements QuranMetadataProvider {

    private final Map<String, Integer> surahAyahCounts;

    public JsonQuranMetadataProvider(ResourceLoader resourceLoader, ObjectMapper objectMapper) {
        try (InputStream inputStream = resourceLoader.getResource("classpath:quran-metadata.json").getInputStream()) {
            Map<String, Map<String, Integer>> data = objectMapper.readValue(inputStream, new TypeReference<>() {});
            this.surahAyahCounts = Objects.requireNonNull(data.get("surahs"), "quran metadata is missing surah counts");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int getMaxAyahForSurah(SurahRank surahRank) {
       Integer maxAyahCount = this.surahAyahCounts.get(String.valueOf(surahRank.value()));
       if (maxAyahCount == null) {
           throw new IllegalArgumentException("Unknown surah rank: " + surahRank.value());
       }
       return maxAyahCount;
    }
}
