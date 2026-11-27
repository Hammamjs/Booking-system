package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.modules.authentication.application.events.ForgotPasswordEmailEvent;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.application.port.out.TokenStore;
import com.app.booking.modules.authentication.domain.model.StoredToken;
import com.app.booking.modules.authentication.domain.model.TokenStatus;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.domain.model.Role;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.context.ApplicationEventPublisher;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ForgotPasswordUseCaseTest {

    @Mock
    private UserApi userApi;

    @Mock
    private TokenHasher hasher;

    @Mock
    private TokenStore tokenStore;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private ForgotPasswordUseCase useCase;

    private UUID userId;
    private UserResult user;

    @BeforeEach
    void setup() {

        useCase = new ForgotPasswordUseCase(
                userApi,
                hasher,
                tokenStore,
                eventPublisher
        );

        userId = UUID.randomUUID();

        user = new UserResult(
                userId,
                "test",
                "test@gmail.com",
                Role.USER,
                true,
                false,
                null
        );
    }

    @Test
    void shouldRequestPasswordResetSuccessfully() {

        when(userApi.findByEmail(user.email())).thenReturn(user);

        when(hasher.hash(anyString())).thenReturn("hashed-code");

        useCase.execute(user.email());

        verify(tokenStore).savedByUserId(
                argThat(token ->
                        token.tokenHash().equals("hashed-code")
                                && token.status() == TokenStatus.PENDING
                ),
                eq(userId),
                eq(Duration.ofMinutes(15))
        );

        verify(eventPublisher).publishEvent(
                any(ForgotPasswordEmailEvent.class)
        );

        verify(hasher).hash(anyString());
    }

    @Test
    void shouldGenerateExactlySixDigitCode() {

        when(userApi.findByEmail(user.email())).thenReturn(user);

        when(hasher.hash(anyString())).thenReturn("hashed-code");

        useCase.execute(user.email());

        verify(hasher).hash(argThat(code ->
                Pattern.matches("\\d{6}", code)
        ));
    }

    @Test
    void shouldPublishCorrectEmailEvent() {

        when(userApi.findByEmail(user.email())).thenReturn(user);

        when(hasher.hash(anyString())).thenReturn("hashed-code");

        useCase.execute(user.email());

        ArgumentCaptor<ForgotPasswordEmailEvent> captor =
                ArgumentCaptor.forClass(ForgotPasswordEmailEvent.class);

        verify(eventPublisher).publishEvent(captor.capture());

        ForgotPasswordEmailEvent event = captor.getValue();

        assertEquals(user.email(), event.email());
        assertEquals(user.username(), event.username());
        assertEquals(15, event.expirationMinutes());

        assertNotNull(event.code());
        assertTrue(Pattern.matches("\\d{6}", event.code()));
    }

    @Test
    void shouldNotGenerateCodeWhenUserIsDeleted() {

        UserResult deletedUser = new UserResult(
                userId,
                "test",
                "test@gmail.com",
                Role.USER,
                true,
                true,
                null
        );

        when(userApi.findByEmail(user.email())).thenReturn(deletedUser);

        useCase.execute(user.email());

        verifyNoInteractions(hasher, tokenStore, eventPublisher);
    }

    @Test
    void shouldNotGenerateCodeWhenUserHasDeletedAt() {

        UserResult deletedUser = new UserResult(
                userId,
                "test",
                "test@gmail.com",
                Role.USER,
                true,
                false,
                Instant.now()
        );

        when(userApi.findByEmail(user.email())).thenReturn(deletedUser);

        useCase.execute(user.email());

        verifyNoInteractions(hasher, tokenStore, eventPublisher);
    }

    @Test
    void shouldNotSaveTokenWhenHashingFails() {

        when(userApi.findByEmail(user.email())).thenReturn(user);

        when(hasher.hash(anyString()))
                .thenThrow(new RuntimeException("Hashing failed"));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(user.email())
        );

        verifyNoInteractions(tokenStore, eventPublisher);
    }

    @Test
    void shouldNotPublishEventWhenRedisFails() {

        when(userApi.findByEmail(user.email())).thenReturn(user);

        when(hasher.hash(anyString())).thenReturn("hashed-code");

        doThrow(new RuntimeException("Redis unavailable"))
                .when(tokenStore)
                .savedByUserId(
                        any(StoredToken.class),
                        eq(userId),
                        eq(Duration.ofMinutes(15))
                );

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(user.email())
        );

        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void shouldPropagateExceptionWhenEmailPublishingFails() {

        when(userApi.findByEmail(user.email())).thenReturn(user);

        when(hasher.hash(anyString())).thenReturn("hashed-code");

        doThrow(new RuntimeException("Email publishing failed"))
                .when(eventPublisher)
                .publishEvent(any(ForgotPasswordEmailEvent.class));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(user.email())
        );

        verify(tokenStore).savedByUserId(
                any(StoredToken.class),
                eq(userId),
                eq(Duration.ofMinutes(15))
        );
    }

    @Test
    void shouldPropagateExceptionWhenUserDoesNotExist() {

        when(userApi.findByEmail("unknown@gmail.com"))
                .thenThrow(new RuntimeException("User not found"));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute("unknown@gmail.com")
        );

        verifyNoInteractions(hasher, tokenStore, eventPublisher);
    }
}
