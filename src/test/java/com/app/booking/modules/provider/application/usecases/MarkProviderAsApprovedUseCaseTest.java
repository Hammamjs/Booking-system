package com.app.booking.modules.provider.application.usecases;

import com.app.booking.modules.provider.application.mapper.ProviderResultMapper;
import com.app.booking.modules.provider.application.result.ProviderResult;
import com.app.booking.modules.provider.domain.exception.ProviderNotExistException;
import com.app.booking.modules.provider.domain.model.Provider;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import com.app.booking.modules.provider.domain.valueObject.ProviderId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarkProviderAsApprovedUseCaseTest {

    @Mock
    private ProviderRepository repository;

    @Mock
    private ProviderResultMapper mapper;

    @InjectMocks
    private MarkProviderAsApprovedUseCase useCase;

    @Test
    void execute_whenProviderExists_shouldApproveSaveAndReturnMappedResult() {
        // Arrange
        UUID rawId = UUID.randomUUID();
        ProviderId providerId = new ProviderId(rawId);
        Provider provider = mock(Provider.class);
        Provider savedProvider = mock(Provider.class);
        ProviderResult expectedResult = mock(ProviderResult.class);

        when(repository.findById(rawId)).thenReturn(Optional.of(provider));
        when(repository.save(provider)).thenReturn(savedProvider);
        when(mapper.toResult(savedProvider)).thenReturn(expectedResult);

        // Act
        ProviderResult actualResult = useCase.execute(providerId);

        // Assert
        assertThat(actualResult).isSameAs(expectedResult);
        verify(repository).findById(rawId);
        verify(provider).approve();
        verify(repository).save(provider);
        verify(mapper).toResult(savedProvider);
        verifyNoMoreInteractions(repository, mapper, provider);
    }

    @Test
    void execute_whenProviderDoesNotExist_shouldThrowProviderNotExistException() {
        // Arrange
        UUID rawId = UUID.randomUUID();
        ProviderId providerId = new ProviderId(rawId);

        when(repository.findById(rawId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(providerId))
                .isInstanceOf(ProviderNotExistException.class);

        verify(repository).findById(rawId);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void execute_whenApproveThrowsException_shouldNotSaveOrMap() {
        // Arrange
        UUID rawId = UUID.randomUUID();
        ProviderId providerId = new ProviderId(rawId);
        Provider provider = mock(Provider.class);
        IllegalStateException domainError = new IllegalStateException("Already approved");

        when(repository.findById(rawId)).thenReturn(Optional.of(provider));
        doThrow(domainError).when(provider).approve();

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(providerId))
                .isSameAs(domainError);

        verify(repository).findById(rawId);
        verify(provider).approve();
        verifyNoMoreInteractions(repository, provider);
        verifyNoInteractions(mapper);
    }
}