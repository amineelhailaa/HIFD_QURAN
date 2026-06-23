package com.quranhifd.backend.identity.infrastructure.security;

import com.quranhifd.backend.identity.application.port.out.CurrentUserProvider;
import com.quranhifd.backend.identity.domain.values.AuthenticatedUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Reads the authenticated principal from the Spring Security context and
 * translates the Keycloak JWT into the domain {@link AuthenticatedUser}.
 * The only class allowed to depend on Spring Security internals — the rest
 * of the application uses the {@link CurrentUserProvider} port.
 */
@Component
public class SecurityContextCurrentUserProvider implements CurrentUserProvider {

    private static final String ROLE_PREFIX = "ROLE_";

    @Override
    public AuthenticatedUser currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("No authenticated JWT in the security context");
        }

        UUID id = UUID.fromString(jwt.getSubject());
        Set<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(authority -> authority.startsWith(ROLE_PREFIX)
                        ? authority.substring(ROLE_PREFIX.length())
                        : authority)
                .collect(Collectors.toUnmodifiableSet());

        return new AuthenticatedUser(id, roles);
    }

    @Override
    public UUID currentUserId() {
        return currentUser().id();
    }

    @Override
    public boolean hasRole(String role) {
        return currentUser().hasRole(role);
    }
}
