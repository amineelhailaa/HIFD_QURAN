package com.quranhifd.backend.identity.infrastructure.out.persistence.jpa;

import com.quranhifd.backend.identity.infrastructure.out.persistence.entity.UserProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserProfileJpaRepository extends JpaRepository<UserProfileEntity, UUID> {
}
