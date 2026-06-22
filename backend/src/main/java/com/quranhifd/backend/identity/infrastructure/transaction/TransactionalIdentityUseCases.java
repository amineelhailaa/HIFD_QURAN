package com.quranhifd.backend.identity.infrastructure.transaction;

import com.quranhifd.backend.identity.application.dto.UserProfileResult;
import com.quranhifd.backend.identity.application.port.in.SyncCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.application.port.in.UpdateCurrentUserProfileUseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class TransactionalIdentityUseCases {

    public static class TransactionalSyncCurrentUserProfileUseCase implements SyncCurrentUserProfileUseCase {
        private final SyncCurrentUserProfileUseCase delegate;

        public TransactionalSyncCurrentUserProfileUseCase(SyncCurrentUserProfileUseCase delegate) {
            this.delegate = delegate;
        }

        @Override
        @Transactional
        public void execute(UUID userId, String displayName) {
            delegate.execute(userId, displayName);
        }
    }

    public static class TransactionalUpdateCurrentUserProfileUseCase implements UpdateCurrentUserProfileUseCase {
        private final UpdateCurrentUserProfileUseCase delegate;

        public TransactionalUpdateCurrentUserProfileUseCase(UpdateCurrentUserProfileUseCase delegate) {
            this.delegate = delegate;
        }

        @Override
        @Transactional
        public UserProfileResult execute(UUID userId, String displayName, UUID preferredReciterId, String language) {
            return delegate.execute(userId, displayName, preferredReciterId, language);
        }
    }
}
