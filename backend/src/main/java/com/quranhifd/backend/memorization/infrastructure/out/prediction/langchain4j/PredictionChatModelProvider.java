package com.quranhifd.backend.memorization.infrastructure.out.prediction.langchain4j;

import dev.langchain4j.model.chat.ChatModel;

public interface PredictionChatModelProvider {
    boolean supports(String provider);
    ChatModel create(PredictionProperties properties);
}
