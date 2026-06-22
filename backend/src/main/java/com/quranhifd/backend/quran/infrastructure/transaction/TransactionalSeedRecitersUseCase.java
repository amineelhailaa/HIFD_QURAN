package com.quranhifd.backend.quran.infrastructure.transaction;

import com.quranhifd.backend.quran.application.port.in.SeedRecitersUseCase;
import org.springframework.transaction.annotation.Transactional;

public class TransactionalSeedRecitersUseCase implements SeedRecitersUseCase {

    private final SeedRecitersUseCase delegate;

    public TransactionalSeedRecitersUseCase(SeedRecitersUseCase delegate) {

        this.delegate = delegate;
    }

    @Override
    @Transactional
    public void execute() {
        delegate.execute();
    }
}
