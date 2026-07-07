package com.quranhifd.backend.memorization.infrastructure.out.prediction.langchain4j;

import com.quranhifd.backend.memorization.application.exception.PredictionUnavailableException;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PredictionModelFactory {

    private final PredictionProperties properties;
    private final List<PredictionChatModelProvider> providers;

    public PredictionModelFactory(PredictionProperties properties,
                                  List<PredictionChatModelProvider> providers) {
        this.properties = properties;
        this.providers = providers;
    }

    public ChatModel createModel() {
        String provider = requireConfigured(properties.provider(), "prediction.provider");
        requireConfigured(properties.model(), "prediction.model");
        requireConfigured(properties.apiKey(), "prediction.api-key");

        return providers.stream()
                .filter(candidate -> candidate.supports(provider))
                .findFirst()
                .orElseThrow(() -> new PredictionUnavailableException(
                        "Unsupported prediction provider: " + provider))
                .create(properties);
    }

    private String requireConfigured(String value, String propertyName) {
        if (value == null || value.isBlank()) {
            throw new PredictionUnavailableException("Missing prediction configuration: " + propertyName);
        }
        return value;
    }
}
