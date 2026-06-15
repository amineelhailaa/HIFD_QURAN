package com.quranhifd.backend.quran.infrastructure.in.command;

import com.quranhifd.backend.quran.application.port.in.SeedRecitersUseCase;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("seed")
@ConditionalOnProperty(name = "app.command", havingValue = "seed-reciters")
public class ReciterSeedRunner implements CommandLineRunner {

    private final SeedRecitersUseCase seedRecitersUseCase;

    public ReciterSeedRunner(SeedRecitersUseCase seedRecitersUseCase) {
        this.seedRecitersUseCase = seedRecitersUseCase;
    }

    @Override
    public void run(String... args) {
        seedRecitersUseCase.execute();
    }
}
