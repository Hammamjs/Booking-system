package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.modules.authentication.application.command.RegistrationCommand;
import com.app.booking.modules.authentication.application.events.RegistrationCompleteEvent;
import com.app.booking.modules.authentication.application.port.out.ActivationTokenGenerator;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.application.port.out.TokenStore;
import com.app.booking.modules.authentication.domain.model.Credential;
import com.app.booking.modules.authentication.domain.repository.CredentialRepository;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.command.CreateUserCommand;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.api.exception.EmailAlreadyExistException;
import com.app.booking.modules.user.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RegistrationUseCaseTest {

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-11-23T10:00:00Z"),
            ZoneOffset.UTC
    );

    @Mock
    private TokenHasher tokenHasher;
    @Mock
    private ActivationTokenGenerator tokenGenerator;
    @Mock
    private TokenStore tokenStore;
    @Mock
    private UserApi userApi;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private CredentialRepository repository;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    private RegistrationUseCase useCase;

    @BeforeEach
    void setup() {
        useCase = new RegistrationUseCase(
                userApi,
                passwordEncoder,
                repository,
                tokenHasher,
                tokenGenerator,
                tokenStore,
                clock,
                eventPublisher
        );
    }

    @Test
    void shouldThrowWhenEmailAlreadyExists() {
        var command = new RegistrationCommand("test", "test@gmail.com", "pass12345", "http://localhost");

        when(userApi.existsByEmail(command.email())).thenReturn(true);

        assertThrows(EmailAlreadyExistException.class, () -> useCase.execute(command));

        verify(userApi, never()).createUser(any());
        verifyNoInteractions(passwordEncoder, repository, tokenGenerator, tokenHasher, tokenStore, eventPublisher);
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        var command = new RegistrationCommand("test", "test@gmail.com", "pass12345", "http://localhost");

        UUID userId = UUID.randomUUID();

        var user = new UserResult(userId, "test", "test@gmail.com", Role.USER, true, false, Instant.now());

        String rawToken = "activation-token";
        String tokenHash = "token-hash";
        String passwordHash = "encoded-password";

        when(userApi.createUser(any(CreateUserCommand.class))).thenReturn(user);

        when(passwordEncoder.encode(command.passwordHash())).thenReturn(passwordHash);
        when(tokenGenerator.generate()).thenReturn(rawToken);
        when(tokenHasher.hash(rawToken)).thenReturn(tokenHash);

        String result = useCase.execute(command);

        verify(userApi).createUser(any(CreateUserCommand.class));
        verify(passwordEncoder).encode(command.passwordHash());

        ArgumentCaptor<Credential> credentialCaptor = ArgumentCaptor.forClass(Credential.class);

        verify(repository).save(credentialCaptor.capture());

        Credential savedCredential = credentialCaptor.getValue();

        assertEquals(userId, savedCredential.getUserId());
        assertEquals(passwordHash, savedCredential.getPasswordHash().value());

        verify(tokenStore).saveByTokenHash(tokenHash, userId, Duration.ofHours(24));

        verify(eventPublisher).publishEvent(any(RegistrationCompleteEvent.class));

    }

    @Test
    void shouldHashActivationTokenBeforeStoringIt() {
        var command = new RegistrationCommand(
                "test@gmail.com",
                "test",
                "pass12345",
                "http://localhost:3000"
        );

        UUID userId = UUID.randomUUID();

        var user = new UserResult(
                userId,
                "test",
                "test@gmail.com",
                Role.USER,
                false,
                false,
                Instant.now()
        );

        when(userApi.existsByEmail(anyString())).thenReturn(false);
        when(userApi.createUser(any())).thenReturn(user);
        when(passwordEncoder.encode(anyString())).thenReturn("password-hash");
        when(tokenGenerator.generate()).thenReturn("raw-token");
        when(tokenHasher.hash("raw-token")).thenReturn("hashed-token");

        useCase.execute(command);

        verify(tokenHasher).hash("raw-token");
        verify(tokenStore).saveByTokenHash("hashed-token", userId, Duration.ofHours(24));
    }

    @Test
    void shouldPublishRegistrationCompleteEvent() {

        var command = new RegistrationCommand(
                "test@gmail.com",
                "test",
                "pass12345",
                "http://localhost:3000"
        );

        UUID userId = UUID.randomUUID();

        var user = new UserResult(
                userId,
                "test",
                "test@gmail.com",
                Role.USER,
                false,
                false,
                Instant.now()
        );

        when(userApi.existsByEmail(anyString())).thenReturn(false);
        when(userApi.createUser(any())).thenReturn(user);
        when(passwordEncoder.encode(anyString())).thenReturn("password-hash");
        when(tokenGenerator.generate()).thenReturn("raw-token");
        when(tokenHasher.hash(anyString())).thenReturn("hashed-token");


        useCase.execute(command);

        ArgumentCaptor<RegistrationCompleteEvent> eventCaptor =
                ArgumentCaptor.forClass(RegistrationCompleteEvent.class);

        verify(eventPublisher).publishEvent(eventCaptor.capture());

        RegistrationCompleteEvent event = eventCaptor.getValue();

        assertEquals(user.username(), event.username());
        assertEquals("test@gmail.com", event.email());
        assertEquals("test", event.username());
        assertEquals("raw-token", event.activationToken());
        assertEquals(command.baseUrl(), event.baseUrl());
    }
}
