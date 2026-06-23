package com.quranhifd.backend.identity.application.usecase;

import com.quranhifd.backend.identity.application.dto.UserProfileResult;
import com.quranhifd.backend.identity.domain.model.UserProfile;
import com.quranhifd.backend.identity.domain.exception.UserProfileNotFoundException;
import com.quranhifd.backend.identity.domain.repository.UserProfileRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class UserProfileUseCasesTest {

    private final UserProfileRepository repository = mock(UserProfileRepository.class);
    private final SyncCurrentUserProfileUseCaseImpl syncUseCase = new SyncCurrentUserProfileUseCaseImpl(repository);
    private final GetCurrentUserProfileUseCaseImpl getUseCase = new GetCurrentUserProfileUseCaseImpl(repository);
    private final UpdateCurrentUserProfileUseCaseImpl updateUseCase = new UpdateCurrentUserProfileUseCaseImpl(repository);

    private final UUID userId = UUID.randomUUID();

    @Test
    void syncCreatesProfileWhenNotExists() {
        when(repository.findByUserId(userId)).thenReturn(Optional.empty());

        syncUseCase.execute(userId, "John Doe");

        ArgumentCaptor<UserProfile> captor = ArgumentCaptor.forClass(UserProfile.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getUserId()).isEqualTo(userId);
        assertThat(captor.getValue().getDisplayName()).isEqualTo("John Doe");
    }

    @Test
    void syncUpdatesDisplayNameWhenExists() {
        UserProfile existing = new UserProfile(userId, "Old Name", null, "en");
        when(repository.findByUserId(userId)).thenReturn(Optional.of(existing));

        syncUseCase.execute(userId, "New Name");

        verify(repository).save(existing);
        assertThat(existing.getDisplayName()).isEqualTo("New Name");
    }

    @Test
    void getProfileReturnsResult() {
        UserProfile profile = new UserProfile(userId, "John Doe", null, "en");
        when(repository.findByUserId(userId)).thenReturn(Optional.of(profile));

        UserProfileResult result = getUseCase.execute(userId);

        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.displayName()).isEqualTo("John Doe");
    }

    @Test
    void getProfileThrowsWhenNotFound() {
        when(repository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getUseCase.execute(userId))
                .isInstanceOf(UserProfileNotFoundException.class);
    }

    @Test
    void updateProfileUpdatesFields() {
        UserProfile existing = new UserProfile(userId, "John Doe", null, "en");
        when(repository.findByUserId(userId)).thenReturn(Optional.of(existing));
        UUID reciterId = UUID.randomUUID();

        UserProfileResult result = updateUseCase.execute(userId, "Jane Doe", reciterId, "fr");

        verify(repository).save(existing);
        assertThat(result.displayName()).isEqualTo("Jane Doe");
        assertThat(result.preferredReciterId()).isEqualTo(reciterId);
        assertThat(result.language()).isEqualTo("fr");
    }
}
