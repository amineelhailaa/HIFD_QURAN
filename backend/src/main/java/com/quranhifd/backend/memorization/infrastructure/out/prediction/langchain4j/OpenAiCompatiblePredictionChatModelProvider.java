package com.quranhifd.backend.memorization.infrastructure.out.prediction.langchain4j;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.stereotype.Component;

@Component
public class OpenAiCompatiblePredictionChatModelProvider implements PredictionChatModelProvider {

    @Override
    public boolean supports(String provider) {
        return "openai-compatible".equalsIgnoreCase(provider) || "openai".equalsIgnoreCase(provider);
    }

    @Override
    public ChatModel create(PredictionProperties properties) {
        var builder = OpenAiChatModel.builder()
                .apiKey(properties.apiKey())
                .modelName(properties.model())
                .timeout(properties.timeoutOrDefault())
                .maxRetries(properties.maxRetriesOrDefault())
                .temperature(properties.temperatureOrDefault());

        if (properties.baseUrl() != null && !properties.baseUrl().isBlank()) {
            builder.baseUrl(properties.baseUrl());
        }

        return builder.build();
    }
}
