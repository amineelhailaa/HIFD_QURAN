package com.quranhifd.backend.memorization.infrastructure.out.ai.langchain;

import com.quranhifd.backend.memorization.application.dto.MemorizationPredictionResult;
import com.quranhifd.backend.memorization.application.dto.StudentMemorizationPredictionProfile;
import com.quranhifd.backend.memorization.application.exception.AiPredictionUnavailableException;
import com.quranhifd.backend.memorization.application.port.out.MemorizationPredictionAiPort;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

@Component
public class LangChainMemorizationPredictionAdapter implements MemorizationPredictionAiPort {

    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String modelName;
    private final Duration timeout;
    private ChatModel chatModel;

    public LangChainMemorizationPredictionAdapter(
            ObjectMapper objectMapper,
            @Value("${ai.memorization.prediction.openai.api-key:}") String apiKey,
            @Value("${ai.memorization.prediction.openai.model:gpt-4o-mini}") String modelName,
            @Value("${ai.memorization.prediction.timeout-seconds:30}") long timeoutSeconds
    ) {
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.modelName = modelName;
        this.timeout = Duration.ofSeconds(timeoutSeconds);
    }

    @Override
    public MemorizationPredictionResult predict(StudentMemorizationPredictionProfile profile) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new AiPredictionUnavailableException("AI prediction is not configured. Missing OpenAI API key.");
        }

        try {
            String profileJson = objectMapper.writeValueAsString(profile);
            String prompt = MemorizationPredictionPromptTemplate.render(profileJson);
            String modelResponse = model().chat(prompt);
            RawPredictionResponse raw = objectMapper.readValue(extractJson(modelResponse), RawPredictionResponse.class);
            return raw.toResult();
        } catch (AiPredictionUnavailableException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AiPredictionUnavailableException("AI prediction service is unavailable or returned invalid JSON.", ex);
        }
    }

    private ChatModel model() {
        if (chatModel == null) {
            chatModel = OpenAiChatModel.builder()
                    .apiKey(apiKey)
                    .modelName(modelName)
                    .temperature(0.2)
                    .responseFormat("json_object")
                    .timeout(timeout)
                    .build();
        }
        return chatModel;
    }

    private String extractJson(String response) {
        String trimmed = response == null ? "" : response.trim();
        if (trimmed.startsWith("```")) {
            int firstLineEnd = trimmed.indexOf('\n');
            int lastFence = trimmed.lastIndexOf("```");
            if (firstLineEnd >= 0 && lastFence > firstLineEnd) {
                return trimmed.substring(firstLineEnd + 1, lastFence).trim();
            }
        }
        return trimmed;
    }

    private record RawPredictionResponse(
            int estimated_months_remaining,
            LocalDate estimated_completion_date,
            MemorizationPredictionResult.ConfidenceLevel confidence,
            double current_progress_percentage,
            String analysis,
            List<String> recommendations
    ) {
        private MemorizationPredictionResult toResult() {
            return new MemorizationPredictionResult(
                    estimated_months_remaining,
                    estimated_completion_date,
                    confidence,
                    current_progress_percentage,
                    analysis,
                    recommendations
            );
        }
    }
}
