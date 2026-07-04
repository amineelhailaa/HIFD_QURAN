package com.quranhifd.backend.quran.infrastructure.in.command;

import com.quranhifd.backend.quran.application.port.in.SeedQuranUseCase;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("seed")
@ConditionalOnProperty(name = "app.command", havingValue = "seed-quran")
public class QuranSeedRunner implements CommandLineRunner {

    private final SeedQuranUseCase seedQuranUseCase;

    public QuranSeedRunner(SeedQuranUseCase seedQuranUseCase) {
        this.seedQuranUseCase = seedQuranUseCase;
    }

    @Override
    public void run(String... args) {
        seedQuranUseCase.execute();
    }
}
