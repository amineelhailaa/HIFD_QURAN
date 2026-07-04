package com.quranhifd.backend.identity.infrastructure.out.keycloak;

import com.quranhifd.backend.identity.application.port.out.IdentityRoleAdminPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class KeycloakRealmRoleAdminAdapter implements IdentityRoleAdminPort {

    private final RestClient restClient;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    public KeycloakRealmRoleAdminAdapter(
            RestClient.Builder builder,
            @Value("${keycloak.admin.server-url}") String serverUrl,
            @Value("${keycloak.admin.realm}") String realm,
            @Value("${keycloak.admin.client-id}") String clientId,
            @Value("${keycloak.admin.client-secret}") String clientSecret
    ) {
        this.restClient = builder.baseUrl(serverUrl).build();
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    @Override
    public Set<String> findRealmRoles(UUID userId) {
        String accessToken = fetchAdminAccessToken();

        List<Map<String, Object>> roles = restClient.get()
                .uri("/admin/realms/{realm}/users/{userId}/role-mappings/realm", realm, userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {
                });

        if (roles == null) {
            return Set.of();
        }

        return roles.stream()
                .map(role -> role.get("name"))
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public Optional<String> findFirstUserAttribute(UUID userId, String attributeName) {
        String accessToken = fetchAdminAccessToken();

        Map<String, Object> user = restClient.get()
                .uri("/admin/realms/{realm}/users/{userId}", realm, userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {
                });

        if (user == null || !(user.get("attributes") instanceof Map<?, ?> attributes)) {
            return Optional.empty();
        }

        Object values = attributes.get(attributeName);
        if (values instanceof List<?> list) {
            return list.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .findFirst();
        }

        if (values instanceof String value && !value.isBlank()) {
            return Optional.of(value);
        }

        return Optional.empty();
    }

    @Override
    public void assignRealmRole(UUID userId, String role) {
        String accessToken = fetchAdminAccessToken();
        Map<String, Object> roleRepresentation = fetchRealmRole(accessToken, role);

        restClient.post()
                .uri("/admin/realms/{realm}/users/{userId}/role-mappings/realm", realm, userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(roleRepresentation))
                .retrieve()
                .toBodilessEntity();
    }

    private String fetchAdminAccessToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);

        Map<String, Object> response = restClient.post()
                .uri("/realms/{realm}/protocol/openid-connect/token", realm)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {
                });

        Object token = response == null ? null : response.get("access_token");
        if (!(token instanceof String accessToken) || accessToken.isBlank()) {
            throw new IllegalStateException("Keycloak admin token response did not include an access token");
        }

        return accessToken;
    }

    private Map<String, Object> fetchRealmRole(String accessToken, String role) {
        Map<String, Object> roleRepresentation = restClient.get()
                .uri("/admin/realms/{realm}/roles/{role}", realm, role)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {
                });

        if (roleRepresentation == null || roleRepresentation.isEmpty()) {
            throw new IllegalStateException("Keycloak role was not found: " + role);
        }

        return roleRepresentation;
    }
}
