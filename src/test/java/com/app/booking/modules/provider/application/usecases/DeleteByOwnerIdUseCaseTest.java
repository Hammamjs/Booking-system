package com.app.booking.modules.provider.application.usecases;

import com.app.booking.modules.authentication.infrastructure.security.CurrentUser;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteByOwnerIdUseCaseTest {

    @Mock
    private ProviderRepository repository;

    @Mock
    private CurrentUser currentUser;

    @InjectMocks
    private DeleteByOwnerIdUseCase useCase;

    @Test
    void execute_shouldDeleteProviderByOwnerUserId_andReturnNull() {
        UUID ownerId = UUID.randomUUID();
        when(currentUser.getId()).thenReturn(ownerId);

        Void result = useCase.execute(null);

        assertThat(result).isNull();
        verify(currentUser).getId();
        verify(repository).deleteByOwnerUserId(ownerId);
        verifyNoMoreInteractions(repository, currentUser);
    }

    @Test
    void execute_whenCurrentUserIsNull_shouldThrowNullPointerException() {
        IllegalArgumentException autheError = new IllegalArgumentException("User is not authenticated");


        when(currentUser.getId()).thenThrow(autheError);

        assertThatThrownBy(() -> useCase.execute(null))
                .isSameAs(autheError);

        verify(currentUser).getId();
        verifyNoInteractions(repository);
    }

    @Test
    void execute_whenRepositoryThrowsException_shouldPropagateException() {
        UUID ownerId = UUID.randomUUID();
        RuntimeException dbError = new RuntimeException("Database failure");
        when(currentUser.getId()).thenReturn(ownerId);
        doThrow(dbError).when(repository).deleteByOwnerUserId(ownerId);

        assertThatThrownBy(() -> useCase.execute(null))
                .isSameAs(dbError);

        verify(currentUser).getId();
        verify(repository).deleteByOwnerUserId(ownerId);
    }
}