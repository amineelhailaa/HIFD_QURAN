package com.quranhifd.backend.identity.infrastructure.in.web.dto;

import java.util.Set;
import java.util.UUID;

public record CurrentUserResponse(UUID userId, Set<String> roles) {
}
