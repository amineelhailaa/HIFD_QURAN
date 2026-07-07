package com.quranhifd.backend.memorization.infrastructure.out.prediction.langchain4j;

import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Component;

@Component
public class AnthropicPredictionChatModelProvider implements PredictionChatModelProvider {

    @Override
    public boolean supports(String provider) {
        return "anthropic".equalsIgnoreCase(provider);
    }

    @Override
    public ChatModel create(PredictionProperties properties) {
        var builder = AnthropicChatModel.builder()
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
