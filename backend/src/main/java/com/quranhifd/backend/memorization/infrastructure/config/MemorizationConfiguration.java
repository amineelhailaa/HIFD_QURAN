package com.quranhifd.backend.memorization.infrastructure.config;

import com.quranhifd.backend.memorization.domain.service.SessionGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MemorizationConfiguration {

    @Bean
    public SessionGenerator sessionGenerator() {
        return new SessionGenerator();
    }
}
