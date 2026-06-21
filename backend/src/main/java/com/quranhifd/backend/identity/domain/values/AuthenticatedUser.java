package com.quranhifd.backend.identity.domain.values;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * The authenticated principal as the application understands it — a stable
 * user id (the Keycloak {@code sub} claim) plus the roles granted by the
 * identity provider. Pure domain value object: no framework dependencies.
 */
public record AuthenticatedUser(UUID id, Set<String> roles) {
    public AuthenticatedUser {
        Objects.requireNonNull(id, "id must not be null");
        roles = roles == null ? Set.of() : Set.copyOf(roles);
    }

    public boolean hasRole(String role) {
        return roles.contains(role);
    }
}
