package com.quranhifd.backend.memorization.infrastructure.out.prediction.langchain4j;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "prediction")
public record PredictionProperties(
        String provider,
        String model,
        String apiKey,
        String baseUrl,
        Duration timeout,
        Integer maxRetries,
        Double temperature
) {
    public Duration timeoutOrDefault() {
        return timeout != null ? timeout : Duration.ofSeconds(8);
    }

    public int maxRetriesOrDefault() {
        return maxRetries != null ? maxRetries : 1;
    }

    public double temperatureOrDefault() {
        return temperature != null ? temperature : 0.2;
    }
}
