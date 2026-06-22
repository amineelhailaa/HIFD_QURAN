package com.quranhifd.backend.identity.application.port.in;

import com.quranhifd.backend.identity.application.dto.UserProfileResult;
import java.util.UUID;

public interface UpdateCurrentUserProfileUseCase {
    UserProfileResult execute(UUID userId, String displayName, UUID preferredReciterId, String language);
}
