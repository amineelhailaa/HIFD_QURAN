package com.quranhifd.backend.memorization.infrastructure.out.prediction.langchain4j;

import com.quranhifd.backend.memorization.application.exception.PredictionUnavailableException;
import dev.langchain4j.model.chat.ChatModel;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class PredictionModelFactoryTest {

    @Test
    void rejectsMissingProvider() {
        PredictionModelFactory factory = new PredictionModelFactory(
                new PredictionProperties(null, "model", "key", null, Duration.ofSeconds(1), 1, 0.2),
                List.of()
        );

        assertThrows(PredictionUnavailableException.class, factory::createModel);
    }

    @Test
    void rejectsUnsupportedProvider() {
        PredictionModelFactory factory = new PredictionModelFactory(
                new PredictionProperties("unknown", "model", "key", null, Duration.ofSeconds(1), 1, 0.2),
                List.of()
        );

        assertThrows(PredictionUnavailableException.class, factory::createModel);
    }

    @Test
    void delegatesToMatchingProvider() {
        ChatModel expected = mock(ChatModel.class);
        PredictionChatModelProvider provider = new PredictionChatModelProvider() {
            @Override
            public boolean supports(String provider) {
                return "test".equals(provider);
            }

            @Override
            public ChatModel create(PredictionProperties properties) {
                return expected;
            }
        };
        PredictionModelFactory factory = new PredictionModelFactory(
                new PredictionProperties("test", "model", "key", null, Duration.ofSeconds(1), 1, 0.2),
                List.of(provider)
        );

        assertSame(expected, factory.createModel());
    }
}
