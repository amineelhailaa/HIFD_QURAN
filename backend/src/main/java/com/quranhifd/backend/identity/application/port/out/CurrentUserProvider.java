package com.quranhifd.backend.identity.application.port.out;

import com.quranhifd.backend.identity.domain.values.AuthenticatedUser;

import java.util.UUID;

/**
 * Inbound port exposing the currently authenticated user to the rest of the
 * application. Other bounded contexts depend on this port instead of reaching
 * into Spring Security internals, keeping the identity provider an
 * implementation detail of the identity context.
 */
public interface CurrentUserProvider {

    /** The authenticated user, or throws if there is no authenticated request. */
    AuthenticatedUser currentUser();

    /** Convenience accessor for the stable user id (Keycloak {@code sub}). */
    UUID currentUserId();

    boolean hasRole(String role);
}
