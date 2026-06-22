package com.quranhifd.backend.memorization.application.exception;

import java.util.UUID;

public class ReciterNotFoundException extends RuntimeException {
    private final UUID reciterId;

    public ReciterNotFoundException(UUID reciterId) {
        super("Reciter not found: " + reciterId);
        this.reciterId = reciterId;
    }

    public UUID getReciterId() {
        return reciterId;
    }
}
