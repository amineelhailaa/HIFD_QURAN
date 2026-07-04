package com.quranhifd.backend.identity.infrastructure.config;

import com.quranhifd.backend.identity.application.port.in.GetCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.application.port.in.CompleteCurrentUserSignupRoleUseCase;
import com.quranhifd.backend.identity.application.port.in.SyncCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.application.port.in.UpdateCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.application.port.out.IdentityRoleAdminPort;
import com.quranhifd.backend.identity.application.usecase.GetCurrentUserProfileUseCaseImpl;
import com.quranhifd.backend.identity.application.usecase.CompleteCurrentUserSignupRoleUseCaseImpl;
import com.quranhifd.backend.identity.application.usecase.SyncCurrentUserProfileUseCaseImpl;
import com.quranhifd.backend.identity.application.usecase.UpdateCurrentUserProfileUseCaseImpl;
import com.quranhifd.backend.identity.domain.repository.UserProfileRepository;
import com.quranhifd.backend.identity.infrastructure.transaction.TransactionalIdentityUseCases.TransactionalSyncCurrentUserProfileUseCase;
import com.quranhifd.backend.identity.infrastructure.transaction.TransactionalIdentityUseCases.TransactionalUpdateCurrentUserProfileUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IdentityUseCaseConfiguration {

    @Bean
    public GetCurrentUserProfileUseCase getCurrentUserProfileUseCase(UserProfileRepository userProfileRepository) {
        return new GetCurrentUserProfileUseCaseImpl(userProfileRepository);
    }

    @Bean
    public SyncCurrentUserProfileUseCase syncCurrentUserProfileUseCase(UserProfileRepository userProfileRepository) {
        SyncCurrentUserProfileUseCase delegate = new SyncCurrentUserProfileUseCaseImpl(userProfileRepository);
        return new TransactionalSyncCurrentUserProfileUseCase(delegate);
    }

    @Bean
    public CompleteCurrentUserSignupRoleUseCase completeCurrentUserSignupRoleUseCase(IdentityRoleAdminPort roleAdminPort) {
        return new CompleteCurrentUserSignupRoleUseCaseImpl(roleAdminPort);
    }

    @Bean
    public UpdateCurrentUserProfileUseCase updateCurrentUserProfileUseCase(UserProfileRepository userProfileRepository) {
        UpdateCurrentUserProfileUseCase delegate = new UpdateCurrentUserProfileUseCaseImpl(userProfileRepository);
        return new TransactionalUpdateCurrentUserProfileUseCase(delegate);
    }
}
