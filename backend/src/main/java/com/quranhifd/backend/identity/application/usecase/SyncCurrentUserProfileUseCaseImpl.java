package com.quranhifd.backend.identity.application.usecase;

import com.quranhifd.backend.identity.application.port.in.SyncCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.domain.model.UserProfile;
import com.quranhifd.backend.identity.domain.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class SyncCurrentUserProfileUseCaseImpl implements SyncCurrentUserProfileUseCase {

    private final UserProfileRepository repository;

    public SyncCurrentUserProfileUseCaseImpl(UserProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void execute(UUID userId, String displayName) {
        repository.findByUserId(userId)
                .ifPresentOrElse(
                        profile -> {
                            profile.sync(displayName);
                            repository.save(profile);
                        },
                        () -> {
                            UserProfile profile = new UserProfile(userId, displayName, null, "en");
                            repository.save(profile);
                        }
                );
    }
}
