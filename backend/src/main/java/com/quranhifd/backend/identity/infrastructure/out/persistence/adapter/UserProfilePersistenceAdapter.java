package com.quranhifd.backend.identity.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.identity.domain.model.UserProfile;
import com.quranhifd.backend.identity.domain.repository.UserProfileRepository;
import com.quranhifd.backend.identity.infrastructure.out.persistence.entity.UserProfileEntity;
import com.quranhifd.backend.identity.infrastructure.out.persistence.jpa.UserProfileJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class UserProfilePersistenceAdapter implements UserProfileRepository {

    private final UserProfileJpaRepository repository;

    public UserProfilePersistenceAdapter(UserProfileJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<UserProfile> findByUserId(UUID userId) {
        return repository.findById(userId)
                .map(this::toDomain);
    }

    @Override
    public void save(UserProfile userProfile) {
        repository.save(toEntity(userProfile));
    }

    private UserProfile toDomain(UserProfileEntity entity) {
        return new UserProfile(
                entity.getUserId(),
                entity.getDisplayName(),
                entity.getPreferredReciterId(),
                entity.getLanguage()
        );
    }

    private UserProfileEntity toEntity(UserProfile userProfile) {
        UserProfileEntity entity = repository.findById(userProfile.getUserId())
                .orElse(new UserProfileEntity());

        entity.setUserId(userProfile.getUserId());
        entity.setDisplayName(userProfile.getDisplayName());
        entity.setPreferredReciterId(userProfile.getPreferredReciterId());
        entity.setLanguage(userProfile.getLanguage());

        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(java.time.LocalDateTime.now());
        }

        return entity;
    }
}
