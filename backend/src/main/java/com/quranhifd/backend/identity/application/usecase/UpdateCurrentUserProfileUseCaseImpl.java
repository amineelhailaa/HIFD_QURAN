package com.quranhifd.backend.identity.application.usecase;

import com.quranhifd.backend.identity.application.dto.UserProfileResult;
import com.quranhifd.backend.identity.application.port.in.UpdateCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.domain.model.UserProfile;
import com.quranhifd.backend.identity.domain.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateCurrentUserProfileUseCaseImpl implements UpdateCurrentUserProfileUseCase {

    private final UserProfileRepository repository;

    public UpdateCurrentUserProfileUseCaseImpl(UserProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public UserProfileResult execute(UUID userId, String displayName, UUID preferredReciterId, String language) {
        UserProfile profile = repository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User profile not found for ID: " + userId));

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
