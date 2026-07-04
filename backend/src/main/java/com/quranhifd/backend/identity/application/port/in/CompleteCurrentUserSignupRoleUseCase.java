package com.quranhifd.backend.identity.application.port.in;

import com.quranhifd.backend.identity.domain.values.AuthenticatedUser;

public interface CompleteCurrentUserSignupRoleUseCase {
    void execute(AuthenticatedUser user);
}
