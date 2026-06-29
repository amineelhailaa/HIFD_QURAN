package com.quranhifd.backend.identity.application.usecase;

import com.quranhifd.backend.identity.application.port.in.CompleteCurrentUserSignupRoleUseCase;
import com.quranhifd.backend.identity.application.port.out.IdentityRoleAdminPort;
import com.quranhifd.backend.identity.domain.exception.SignupRoleAlreadySelectedException;
import com.quranhifd.backend.identity.domain.values.AuthenticatedUser;
import com.quranhifd.backend.identity.domain.values.SignupRole;

import java.util.HashSet;
import java.util.Set;

public class CompleteCurrentUserSignupRoleUseCaseImpl implements CompleteCurrentUserSignupRoleUseCase {

    private static final String ACCOUNT_TYPE_ATTRIBUTE = "accountType";
    private static final Set<String> SELF_SERVICE_ROLES = Set.of(SignupRole.STUDENT.name(), SignupRole.TEACHER.name());

    private final IdentityRoleAdminPort roleAdminPort;

    public CompleteCurrentUserSignupRoleUseCaseImpl(IdentityRoleAdminPort roleAdminPort) {
        this.roleAdminPort = roleAdminPort;
    }

    @Override
    public void execute(AuthenticatedUser user) {
        String accountType = roleAdminPort.findFirstUserAttribute(user.id(), ACCOUNT_TYPE_ATTRIBUTE)
                .orElseThrow(() -> new IllegalArgumentException("Account type is required"));
        SignupRole signupRole = SignupRole.from(accountType);
        Set<String> currentRoles = new HashSet<>(roleAdminPort.findRealmRoles(user.id()));
        currentRoles.addAll(user.roles());

        boolean hasSelfServiceRole = currentRoles.stream().anyMatch(SELF_SERVICE_ROLES::contains);
        if (hasSelfServiceRole) {
            if (currentRoles.contains(signupRole.name())) {
                return;
            }

            throw new SignupRoleAlreadySelectedException();
        }

        roleAdminPort.assignRealmRole(user.id(), signupRole.name());
    }
}
