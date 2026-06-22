package com.quranhifd.backend.identity.application.port.in;

import java.util.UUID;

public interface SyncCurrentUserProfileUseCase {
    void execute(UUID userId, String displayName);
}
