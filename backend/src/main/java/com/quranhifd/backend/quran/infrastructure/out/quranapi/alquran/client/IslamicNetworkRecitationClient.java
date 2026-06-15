package com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.client;

import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto.AudioEditionApiResponse;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto.AudioEditionResponse;
import org.springframework.web.client.RestClient;

import java.util.List;

public class IslamicNetworkRecitationClient {

    private static final String AUDIO_EDITIONS_ENDPOINT =
            "/v1/edition?format=audio&language=ar&type=versebyverse";

    private final RestClient restClient;

    public IslamicNetworkRecitationClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<AudioEditionResponse> fetchRecitations() {
        AudioEditionApiResponse response = restClient
                .get()
                .uri(AUDIO_EDITIONS_ENDPOINT)
                .retrieve()
                .body(AudioEditionApiResponse.class);

        if (response == null) {
            throw new IllegalStateException(
                    "Islamic Network API returned an empty audio edition response"
            );
        }

        if (response.code() != 200) {
            throw new IllegalStateException(
                    "Islamic Network API returned code: " + response.code()
            );
        }

        if (response.data() == null) {
            throw new IllegalStateException(
                    "Islamic Network API response contains no audio editions"
            );
        }

        return response.data();
    }
}
