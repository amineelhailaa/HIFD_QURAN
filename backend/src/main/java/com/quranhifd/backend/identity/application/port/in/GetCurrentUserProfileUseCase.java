package com.quranhifd.backend.identity.application.port.in;

import com.quranhifd.backend.identity.application.dto.UserProfileResult;
import java.util.UUID;

public interface GetCurrentUserProfileUseCase {
    UserProfileResult execute(UUID userId);
}
