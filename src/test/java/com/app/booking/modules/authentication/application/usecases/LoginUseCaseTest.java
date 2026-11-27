package com.app.booking.modules.authentication.application.usecases;


import com.app.booking.modules.authentication.application.command.LoginCommand;
import com.app.booking.modules.authentication.application.dto.LoginResult;
import com.app.booking.modules.authentication.application.port.out.JwtToken;
import com.app.booking.modules.authentication.application.port.out.RefreshTokenGenerator;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.domain.model.Credential;
import com.app.booking.modules.authentication.domain.repository.CredentialRepository;
import com.app.booking.modules.authentication.domain.repository.RefreshTokenRepository;
import com.app.booking.modules.authentication.domain.valueObject.PasswordHash;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.api.exception.EmailNotVerifiedException;
import com.app.booking.modules.user.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoginUseCaseTest {

    @Mock
    private CredentialRepository credentialRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private RefreshTokenGenerator refreshTokenGenerator;

    @Mock
    private TokenHasher hasher;

    @Mock
    private JwtToken token;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserApi api;

    private Clock clock = Clock.fixed(
            Instant.parse("2026-11-23T10:00:00Z"),
            ZoneOffset.UTC
    );


    private LoginUseCase useCase;

    @BeforeEach
    void setup() {
        useCase = new LoginUseCase(api, credentialRepository, refreshTokenRepository, refreshTokenGenerator, hasher, token, passwordEncoder, clock);
    }

    @Test
    void shouldLoginSuccessfully() {
        var command = new LoginCommand("test@email.com", "pass12345");

        UUID id = UUID.randomUUID();

        var user = new UserResult(id, "test", "test@gmail.com", Role.USER, true, false, Instant.now());

        var credential = Credential.create(id, new PasswordHash("hashed-password"), clock);

        when(api.findByEmail(command.email())).thenReturn(user);

        when(credentialRepository.findByUserId(user.id())).thenReturn(Optional.of(credential));

        when(passwordEncoder.matches("pass12345", credential.getPasswordHash().value())).thenReturn(true);

        when(token.generateAccessToken(user.id())).thenReturn("access-token");

        when(refreshTokenGenerator.generate()).thenReturn("raw-refresh-token");

        when(hasher.hash("raw-refresh-token")).thenReturn("hashed-refresh-token");

        LoginResult result = useCase.execute(command);

        assertNotNull(result);
        assertEquals("access-token", result.accessToken());
        assertEquals("raw-refresh-token", result.refreshToken());
        assertEquals(user, result.user());

        verify(refreshTokenRepository).save(argThat(savedToken ->
                savedToken.getUserId().equals(user.id())
                        && savedToken.getTokenHash().value().equals("hashed-refresh-token")
                        && savedToken.getExpiresAt() != null
        ));
    }

    @Test
    void shouldThrowWhenEmailNotVerified() {
        var command = new LoginCommand("test@gmail.com", "pass12345");

        UUID id = UUID.randomUUID();

        var user = new UserResult(id, "test", "test@gmail.com", Role.USER, false, false, Instant.now());

        when(api.findByEmail(command.email())).thenReturn(user);

        assertThrows(EmailNotVerifiedException.class, () -> useCase.execute(command));

        verify(credentialRepository, never()).findByUserId(any());

    }
}
