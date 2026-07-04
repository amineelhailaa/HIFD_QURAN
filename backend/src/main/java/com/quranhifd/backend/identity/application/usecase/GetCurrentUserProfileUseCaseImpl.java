package com.quranhifd.backend.identity.application.usecase;

import com.quranhifd.backend.identity.application.dto.UserProfileResult;
import com.quranhifd.backend.identity.application.port.in.GetCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.domain.exception.UserProfileNotFoundException;
import com.quranhifd.backend.identity.domain.repository.UserProfileRepository;

import java.util.UUID;

public class GetCurrentUserProfileUseCaseImpl implements GetCurrentUserProfileUseCase {

    private final UserProfileRepository repository;

    public GetCurrentUserProfileUseCaseImpl(UserProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserProfileResult execute(UUID userId) {
        return repository.findByUserId(userId)
                .map(profile -> new UserProfileResult(
                        profile.getUserId(),
                        profile.getDisplayName(),
                        profile.getPreferredReciterId(),
                        profile.getLanguage()
                ))
                .orElseThrow(() -> new UserProfileNotFoundException(userId));
    }
}
