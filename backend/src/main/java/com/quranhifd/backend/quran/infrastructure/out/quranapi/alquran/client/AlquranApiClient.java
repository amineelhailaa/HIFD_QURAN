package com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.client;

import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto.AlQuranApiResponse;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto.ApiSurahResponse;
import org.springframework.web.client.RestClient;

import java.util.List;

public class AlquranApiClient {

    private static final String QURAN_ENDPOINT = "/v1/quran/quran-uthmani";

    private final RestClient restClient;

    public AlquranApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<ApiSurahResponse> fetchQuran() {
        AlQuranApiResponse response = this.restClient
                .get()
                .uri(QURAN_ENDPOINT)
                .retrieve()
                .body(AlQuranApiResponse.class);

        if (response == null) {
            throw new
                    IllegalStateException(
                    "AlQuran API returned an empty response"
            );
        }

        if (response.code() != 200) {
            throw new
                    IllegalStateException( "AlQuran API returned code: " + response.code());
        }

        if (response.data() == null || response.data().surahs()== null) {
            throw new
                    IllegalStateException(
                    "AlQuran API response contains no surahs"
            );
        }

        return response.data().surahs();
    }
}
