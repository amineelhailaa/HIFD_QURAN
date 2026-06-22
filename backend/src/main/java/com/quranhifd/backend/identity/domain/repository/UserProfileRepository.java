package com.quranhifd.backend.identity.domain.repository;

import com.quranhifd.backend.identity.domain.model.UserProfile;

import java.util.Optional;
import java.util.UUID;

public interface UserProfileRepository {
    Optional<UserProfile> findByUserId(UUID userId);
    void save(UserProfile userProfile);
}
