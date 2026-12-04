package com.app.booking.modules.provider.application.usecases;

import com.app.booking.core.application.port.out.FileStorage;
import com.app.booking.modules.authentication.api.AuthenticationApi;
import com.app.booking.modules.provider.application.command.UpdateProviderCommand;
import com.app.booking.modules.provider.application.mapper.ProviderResultMapper;
import com.app.booking.modules.provider.application.result.ProviderResult;
import com.app.booking.modules.provider.domain.exception.ProviderNotExistException;
import com.app.booking.modules.provider.domain.model.Provider;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateProviderUseCaseTest {

    @Mock
    private ProviderRepository repository;

    @Mock
    private AuthenticationApi authenticationApi;

    @Mock
    private FileStorage fileStorage;

    @Mock
    private ProviderResultMapper mapper;

    @InjectMocks
    private UpdateProviderUseCase useCase;

    @Test
    void execute_withAllFieldsAndNewImage_shouldUpdateUploadReplaceOldImageAndReturnResult() {
        // Arrange
        UUID currentUserId = UUID.randomUUID();
        byte[] imageBytes = new byte[]{1, 2, 3, 4};
        UpdateProviderCommand command = new UpdateProviderCommand(
                "contact@example.com",
                "Updated Title",
                "Updated Description",
                imageBytes,
                "image/jpeg"
        );

        Provider provider = mock(Provider.class);
        Provider savedProvider = mock(Provider.class);
        ProviderResult expectedResult = mock(ProviderResult.class);

        when(authenticationApi.getCurrentUserId()).thenReturn(currentUserId);
        when(repository.findByOwnerUserId(currentUserId)).thenReturn(Optional.of(provider));
        when(provider.getProfileImgKey()).thenReturn("providers/old-image.jpg", "providers/new-image.jpg");
        when(repository.save(provider)).thenReturn(savedProvider);
        when(mapper.toResult(savedProvider)).thenReturn(expectedResult);

        // Act
        ProviderResult actual = useCase.execute(command);

        // Assert
        assertThat(actual).isSameAs(expectedResult);

        ArgumentCaptor<String> uploadedKeyCaptor = ArgumentCaptor.forClass(String.class);
        verify(fileStorage).uploads(uploadedKeyCaptor.capture(), eq(imageBytes), eq("image/jpeg"));
        assertThat(uploadedKeyCaptor.getValue())
                .startsWith("providers/")
                .endsWith(".jpg");

        verify(provider).updateTitle("Updated Title");
        verify(provider).updateDescription("Updated Description");
        verify(provider).updateContactEmail("contact@example.com");
        verify(provider, times(2)).getProfileImgKey();
        verify(provider).updateProfileImgKey(uploadedKeyCaptor.getValue());

        verify(repository).save(provider);
        verify(fileStorage).delete("providers/old-image.jpg");
        verify(mapper).toResult(savedProvider);
        verifyNoMoreInteractions(repository, fileStorage, mapper, provider);
    }

    @Test
    void execute_withPartialFieldsAndNoImage_shouldSkipOptionalUpdatesAndFileStorage() {
        // Arrange
        UUID currentUserId = UUID.randomUUID();
        UpdateProviderCommand command = new UpdateProviderCommand(
                null,
                "Only Title",
                null,
                new byte[0],
                null
        );

        Provider provider = mock(Provider.class);
        Provider savedProvider = mock(Provider.class);
        ProviderResult expectedResult = mock(ProviderResult.class);

        when(authenticationApi.getCurrentUserId()).thenReturn(currentUserId);
        when(repository.findByOwnerUserId(currentUserId)).thenReturn(Optional.of(provider));
        when(provider.getProfileImgKey()).thenReturn("providers/existing.jpg");
        when(repository.save(provider)).thenReturn(savedProvider);
        when(mapper.toResult(savedProvider)).thenReturn(expectedResult);

        // Act
        ProviderResult actual = useCase.execute(command);

        // Assert
        assertThat(actual).isSameAs(expectedResult);

        verify(provider).updateTitle("Only Title");
        verify(provider, never()).updateDescription(any());
        verify(provider, never()).updateContactEmail(any());
        verify(provider, never()).updateProfileImgKey(any());
        verify(provider, times(2)).getProfileImgKey();

        verify(repository).save(provider);
        verify(mapper).toResult(savedProvider);
        verifyNoInteractions(fileStorage);
        verifyNoMoreInteractions(repository, mapper, provider);
    }

    @Test
    void execute_whenDeletingOldImageFails_shouldSwallowExceptionAndStillReturnResult() {
        // Arrange
        UUID currentUserId = UUID.randomUUID();
        byte[] imageBytes = new byte[]{10, 20};
        UpdateProviderCommand command = new UpdateProviderCommand(
                null,
                null,
                null,
                imageBytes,
                "image/jpeg"
        );

        Provider provider = mock(Provider.class);
        Provider savedProvider = mock(Provider.class);
        ProviderResult expectedResult = mock(ProviderResult.class);

        when(authenticationApi.getCurrentUserId()).thenReturn(currentUserId);
        when(repository.findByOwnerUserId(currentUserId)).thenReturn(Optional.of(provider));
        when(provider.getProfileImgKey()).thenReturn("providers/old.jpg", "providers/new.jpg");
        when(repository.save(provider)).thenReturn(savedProvider);
        doThrow(new RuntimeException("S3 delete failed")).when(fileStorage).delete("providers/old.jpg");
        when(mapper.toResult(savedProvider)).thenReturn(expectedResult);

        // Act
        ProviderResult actual = useCase.execute(command);

        // Assert
        assertThat(actual).isSameAs(expectedResult);
        verify(fileStorage).uploads(anyString(), eq(imageBytes), eq("image/jpeg"));
        verify(fileStorage).delete("providers/old.jpg");
        verify(mapper).toResult(savedProvider);
    }

    @Test
    void execute_whenProviderDoesNotExist_shouldThrowProviderNotExistException() {
        // Arrange
        UUID currentUserId = UUID.randomUUID();
        UpdateProviderCommand command = new UpdateProviderCommand(
                null,
                "Only Title",
                null,
                new byte[0],
                null
        );

        when(authenticationApi.getCurrentUserId()).thenReturn(currentUserId);
        when(repository.findByOwnerUserId(currentUserId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(ProviderNotExistException.class);

        verify(authenticationApi).getCurrentUserId();
        verify(repository).findByOwnerUserId(currentUserId);
        verifyNoInteractions(fileStorage, mapper);
        verifyNoMoreInteractions(authenticationApi, repository);
    }
}