package com.app.booking.modules.provider.application.usecases;

import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import com.app.booking.modules.provider.domain.valueObject.ProviderId;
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
class DeleteProviderUseCaseTest {

    @Mock
    private ProviderRepository repository;

    @InjectMocks
    private DeleteProviderUseCase useCase;

    @Test
    void execute_shouldDeleteProviderById_andReturnNull() {
        // Arrange
        UUID rawProviderId = UUID.randomUUID();
        ProviderId providerId = new ProviderId(rawProviderId);

        // Act
        Void result = useCase.execute(providerId);

        // Assert
        assertThat(result).isNull();
        verify(repository).delete(rawProviderId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void execute_whenProviderIdIsNull_shouldThrowNullPointerException() {
        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(null))
                .isInstanceOf(NullPointerException.class);

        verifyNoInteractions(repository);
    }

    @Test
    void execute_whenRepositoryThrowsException_shouldPropagateException() {
        // Arrange
        UUID rawProviderId = UUID.randomUUID();
        ProviderId providerId = new ProviderId(rawProviderId);
        RuntimeException dbError = new RuntimeException("Failed to delete provider");
        doThrow(dbError).when(repository).delete(rawProviderId);

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(providerId))
                .isSameAs(dbError);

        verify(repository).delete(rawProviderId);
    }
}