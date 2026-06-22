package com.quranhifd.backend.identity.application.usecase;

import com.quranhifd.backend.identity.application.dto.UserProfileResult;
import com.quranhifd.backend.identity.application.port.in.GetCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.domain.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetCurrentUserProfileUseCaseImpl implements GetCurrentUserProfileUseCase {

    private final UserProfileRepository repository;

    public GetCurrentUserProfileUseCaseImpl(UserProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResult execute(UUID userId) {
        return repository.findByUserId(userId)
                .map(profile -> new UserProfileResult(
                        profile.getUserId(),
                        profile.getDisplayName(),
                        profile.getPreferredReciterId(),
                        profile.getLanguage()
                ))
                .orElseThrow(() -> new IllegalArgumentException("User profile not found for ID: " + userId));
    }
}
