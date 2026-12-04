package com.app.booking.modules.provider.application.usecases;

import com.app.booking.core.application.port.out.FileStorage;
import com.app.booking.modules.authentication.api.AuthenticationApi;
import com.app.booking.modules.authentication.api.ForbiddenException;
import com.app.booking.modules.provider.application.command.CreateProviderCommand;
import com.app.booking.modules.provider.application.mapper.ProviderResultMapper;
import com.app.booking.modules.provider.application.result.ProviderResult;
import com.app.booking.modules.provider.domain.exception.ProviderAlreadyExistsException;
import com.app.booking.modules.provider.domain.model.Provider;
import com.app.booking.modules.provider.domain.model.Type;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import com.app.booking.modules.provider.domain.valueObject.UserId;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.api.enums.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateProviderUseCaseTest {

    @Mock
    private ProviderRepository repository;

    @Mock
    private AuthenticationApi authenticationApi;

    @Mock
    private FileStorage fileStorage;

    @Mock
    private ProviderResultMapper mapper;

    @Mock
    private UserApi userApi;

    @InjectMocks
    private CreateProviderUseCase useCase;

    private UserResult stubUser(UUID userId, Role role) {
        return new UserResult(
                userId,
                "testuser",
                "testuser@example.com",
                role,
                true,
                false,
                null
        );
    }

    @Test
    void shouldCreateProviderWithJpgImage() {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        byte[] imageBytes = "fake-image".getBytes();
        var command = new CreateProviderCommand(
                Type.HOTEL,
                imageBytes,
                "image/png",
                "Grand Stay Hotel",
                "City center hotel",
                "bookings@grandstay.example.com"
        );

        var expectedResult = new ProviderResult(
                UUID.randomUUID(),
                userId,
                "Grand Stay Hotel",
                "City center hotel",
                "https://cdn.example.com/providers/generated.jpg",
                "bookings@grandstay.example.com",
                null,
                now,
                now
        );

        when(authenticationApi.getCurrentUserId()).thenReturn(userId);
        when(repository.findByOwnerUserId(userId)).thenReturn(Optional.empty());
        when(userApi.findById(userId)).thenReturn(stubUser(userId, Role.USER));
        when(mapper.toResult(any(Provider.class))).thenReturn(expectedResult);

        ProviderResult result = useCase.execute(command);

        assertNotNull(result);
        assertEquals(expectedResult.id(), result.id());
        assertEquals(expectedResult.ownerUserId(), result.ownerUserId());
        assertEquals(expectedResult.title(), result.title());
        assertEquals(expectedResult.description(), result.description());
        assertEquals(expectedResult.profile(), result.profile());
        assertEquals(expectedResult.contactEmail(), result.contactEmail());
        assertNull(result.approvedAt());

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        verify(fileStorage).uploads(keyCaptor.capture(), eq(imageBytes), eq("image/png"));
        assertTrue(keyCaptor.getValue().startsWith("providers/"));
        assertTrue(keyCaptor.getValue().endsWith(".jpg"));

        ArgumentCaptor<Provider> providerCaptor = ArgumentCaptor.forClass(Provider.class);
        verify(repository).save(providerCaptor.capture());
        assertEquals(new UserId(userId), providerCaptor.getValue().getOwnerUserId());
        assertEquals(Type.HOTEL, providerCaptor.getValue().getType());
        assertEquals(keyCaptor.getValue(), providerCaptor.getValue().getProfileImgKey());

        verify(mapper).toResult(providerCaptor.getValue());
    }

    @Test
    void shouldCreateProviderWithPdfDocument() {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        byte[] pdfBytes = "fake-pdf".getBytes();
        var command = new CreateProviderCommand(
                Type.HOTEL,
                pdfBytes,
                "application/pdf",
                "Grand Stay Hotel",
                "City center hotel",
                "bookings@grandstay.example.com"
        );

        var expectedResult = new ProviderResult(
                UUID.randomUUID(),
                userId,
                "Grand Stay Hotel",
                "City center hotel",
                "https://cdn.example.com/providers/generated.pdf",
                "bookings@grandstay.example.com",
                null,
                now,
                now
        );

        when(authenticationApi.getCurrentUserId()).thenReturn(userId);
        when(repository.findByOwnerUserId(userId)).thenReturn(Optional.empty());
        when(userApi.findById(userId)).thenReturn(stubUser(userId, Role.USER));
        when(mapper.toResult(any(Provider.class))).thenReturn(expectedResult);

        ProviderResult result = useCase.execute(command);

        assertNotNull(result);
        assertEquals(expectedResult.id(), result.id());

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        verify(fileStorage).uploads(keyCaptor.capture(), eq(pdfBytes), eq("application/pdf"));
        assertTrue(keyCaptor.getValue().startsWith("providers/"));
        assertTrue(keyCaptor.getValue().endsWith(".pdf"));

        verify(repository).save(any(Provider.class));
    }

    @Test
    void shouldThrowExceptionWhenProviderAlreadyExists() {
        UUID userId = UUID.randomUUID();
        var command = new CreateProviderCommand(
                Type.HOTEL,
                null,
                null,
                "Grand Stay Hotel",
                "City center hotel",
                "bookings@grandstay.example.com"
        );

        Provider existingProvider = Provider.create(
                new UserId(userId),
                Type.HOTEL,
                "Existing Hotel",
                "Existing Description",
                "existing@example.com",
                "providers/existing.jpg"
        );

        when(authenticationApi.getCurrentUserId()).thenReturn(userId);
        when(repository.findByOwnerUserId(userId)).thenReturn(Optional.of(existingProvider));

        assertThrows(ProviderAlreadyExistsException.class, () -> useCase.execute(command));

        verifyNoInteractions(userApi, fileStorage, mapper);
        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowForbiddenWhenUserIsAdmin() {
        UUID userId = UUID.randomUUID();
        var command = new CreateProviderCommand(
                Type.HOTEL,
                null,
                null,
                "Grand Stay Hotel",
                "City center hotel",
                "bookings@grandstay.example.com"
        );

        when(authenticationApi.getCurrentUserId()).thenReturn(userId);
        when(repository.findByOwnerUserId(userId)).thenReturn(Optional.empty());
        when(userApi.findById(userId)).thenReturn(stubUser(userId, Role.ADMIN));

        assertThrows(ForbiddenException.class, () -> useCase.execute(command));

        verifyNoInteractions(fileStorage, mapper);
        verify(repository, never()).save(any());
    }
}