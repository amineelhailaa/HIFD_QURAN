package com.quranhifd.backend.identity.application.usecase;

import com.quranhifd.backend.identity.application.dto.UserProfileResult;
import com.quranhifd.backend.identity.application.port.in.UpdateCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.domain.exception.UserProfileNotFoundException;
import com.quranhifd.backend.identity.domain.model.UserProfile;
import com.quranhifd.backend.identity.domain.repository.UserProfileRepository;

import java.util.UUID;

public class UpdateCurrentUserProfileUseCaseImpl implements UpdateCurrentUserProfileUseCase {

    private final UserProfileRepository repository;

    public UpdateCurrentUserProfileUseCaseImpl(UserProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserProfileResult execute(UUID userId, String displayName, UUID preferredReciterId, String language) {
        UserProfile profile = repository.findByUserId(userId)
                .orElseThrow(() -> new UserProfileNotFoundException(userId));

        profile.update(displayName, preferredReciterId, language);
        repository.save(profile);

        return new UserProfileResult(
                profile.getUserId(),
                profile.getDisplayName(),
                profile.getPreferredReciterId(),
                profile.getLanguage()
        );
    }
}
