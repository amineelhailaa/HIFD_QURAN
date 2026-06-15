package com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.client;

import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;

public class IslamicNetworkAudioAvailabilityClient {

    private static final String AUDIO_AVAILABILITY_ENDPOINT =
            "/quran/info/by-ayah/info.txt";

    private final RestClient restClient;

    public IslamicNetworkAudioAvailabilityClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public Map<String, Integer> fetchHighestBitrateByEdition() {
        String response = restClient
                .get()
                .uri(AUDIO_AVAILABILITY_ENDPOINT)
                .retrieve()
                .body(String.class);

        if (response == null || response.isBlank()) {
            throw new IllegalStateException(
                    "Islamic Network CDN returned empty audio availability metadata"
            );
        }

        Map<String, Integer> bitrateByEdition = parseAvailability(response);
        if (bitrateByEdition.isEmpty()) {
            throw new IllegalStateException(
                    "Islamic Network CDN audio availability metadata could not be parsed"
            );
        }

        return Map.copyOf(bitrateByEdition);
    }

    private Map<String, Integer> parseAvailability(String response) {
        Map<String, Integer> bitrateByEdition = new HashMap<>();
        int currentBitrate = 0;

        for (String line : response.lines().toList()) {
            String value = removeTreePrefix(line);

            if (value.matches("\\d+")) {
                currentBitrate = Integer.parseInt(value);
            } else if (currentBitrate > 0 && value.matches("[a-z]{2}\\..+")) {
                bitrateByEdition.merge(value, currentBitrate, Math::max);
            }
        }

        return bitrateByEdition;
    }

    private String removeTreePrefix(String line) {
        return line.replaceFirst("^[\\s│├└─]+", "").strip();
    }
}
