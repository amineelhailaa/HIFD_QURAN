package com.quranhifd.backend.identity.application.port.out;

import java.util.UUID;
import java.util.Set;
import java.util.Optional;

public interface IdentityRoleAdminPort {
    Set<String> findRealmRoles(UUID userId);

    Optional<String> findFirstUserAttribute(UUID userId, String attributeName);

    void assignRealmRole(UUID userId, String role);
}
