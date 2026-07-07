package com.quranhifd.backend.memorization.infrastructure.config;

import com.quranhifd.backend.memorization.infrastructure.out.prediction.langchain4j.PredictionProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(PredictionProperties.class)
public class PredictionConfiguration {
}
