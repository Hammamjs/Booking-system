package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.modules.authentication.application.command.RefreshTokenCommand;
import com.app.booking.modules.authentication.application.dto.LoginResult;
import com.app.booking.modules.authentication.application.port.out.JwtToken;
import com.app.booking.modules.authentication.application.port.out.RefreshTokenGenerator;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.domain.exception.RefreshTokenNotFoundException;
import com.app.booking.modules.authentication.domain.model.RefreshToken;
import com.app.booking.modules.authentication.domain.repository.RefreshTokenRepository;
import com.app.booking.modules.authentication.domain.valueObject.TokenHash;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenUseCaseTest {

    private final String rawToken = "old-refresh-token";
    private final String hashedToken = "hashed-old-token";
    @Mock
    private RefreshTokenGenerator tokenGenerator;
    @Mock
    private JwtToken token;
    @Mock
    private RefreshTokenRepository repository;
    @Mock
    private TokenHasher hasher;
    @Mock
    private UserApi userApi;
    private Clock clock;
    private RefreshTokenUseCase useCase;
    private UUID userId;
    private UserResult user;
    private RefreshToken refreshToken;

    @BeforeEach
    void setup() {

        clock = Clock.fixed(
                Instant.parse("2026-11-27T10:00:00Z"),
                ZoneOffset.UTC
        );

        useCase = new RefreshTokenUseCase(
                tokenGenerator,
                token,
                repository,
                hasher,
                userApi,
                clock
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

        refreshToken = RefreshToken.create(
                userId,
                new TokenHash(hashedToken),
                clock
        );
    }

    @Test
    void shouldRefreshTokenSuccessfully() {

        var command = new RefreshTokenCommand(rawToken);

        when(hasher.hash(rawToken)).thenReturn(hashedToken);

        when(repository.findByTokenHashForUpdate(hashedToken))
                .thenReturn(Optional.of(refreshToken));

        when(userApi.findById(userId)).thenReturn(user);

        when(tokenGenerator.generate())
                .thenReturn("new-refresh-token");

        when(hasher.hash("new-refresh-token"))
                .thenReturn("hashed-new-refresh-token");

        when(token.generateAccessToken(userId))
                .thenReturn("new-access-token");

        LoginResult result = useCase.execute(command);

        assertNotNull(result);
        assertEquals("new-access-token", result.accessToken());
        assertEquals("new-refresh-token", result.refreshToken());
        assertEquals(user, result.user());

        // Verify old token is revoked and saved
        assertNotNull(refreshToken.getRevokedAt());

        verify(repository, times(2)).save(any(RefreshToken.class));

        verify(repository).save(refreshToken);

        // Verify new token is generated
        verify(tokenGenerator).generate();

        // Verify new access token
        verify(token).generateAccessToken(userId);

        // Verify old token was hashed
        verify(hasher).hash(rawToken);

        // Verify new token was hashed
        verify(hasher).hash("new-refresh-token");
    }

    @Test
    void shouldThrowWhenRefreshTokenDoesNotExist() {

        var command = new RefreshTokenCommand(rawToken);

        when(hasher.hash(rawToken)).thenReturn(hashedToken);

        when(repository.findByTokenHashForUpdate(hashedToken))
                .thenReturn(Optional.empty());

        assertThrows(
                RefreshTokenNotFoundException.class,
                () -> useCase.execute(command)
        );

        verify(repository, never()).save(any());

        verifyNoInteractions(tokenGenerator, token, userApi);
    }

    @Test
    void shouldNotGenerateNewTokenWhenRefreshTokenIsExpired() {

        var command = new RefreshTokenCommand(rawToken);

        Clock expiredClock = Clock.fixed(
                Instant.parse("2027-01-01T10:00:00Z"),
                ZoneOffset.UTC
        );

        RefreshToken expiredToken = RefreshToken.create(
                userId,
                new TokenHash(hashedToken),
                Clock.fixed(
                        Instant.parse("2026-11-01T10:00:00Z"),
                        ZoneOffset.UTC
                )
        );

        RefreshTokenUseCase expiredUseCase = new RefreshTokenUseCase(
                tokenGenerator,
                token,
                repository,
                hasher,
                userApi,
                expiredClock
        );

        when(hasher.hash(rawToken)).thenReturn(hashedToken);

        when(repository.findByTokenHashForUpdate(hashedToken))
                .thenReturn(Optional.of(expiredToken));

        assertThrows(
                RuntimeException.class,
                () -> expiredUseCase.execute(command)
        );

        verify(repository, never()).save(any());

        verifyNoInteractions(tokenGenerator, token, userApi);
    }

    @Test
    void shouldNotRefreshAlreadyRevokedToken() {

        var command = new RefreshTokenCommand(rawToken);

        refreshToken.revoke(clock);

        when(hasher.hash(rawToken)).thenReturn(hashedToken);

        when(repository.findByTokenHashForUpdate(hashedToken))
                .thenReturn(Optional.of(refreshToken));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command)
        );

        verify(repository, never()).save(any());

        verifyNoInteractions(tokenGenerator, token, userApi);
    }

    @Test
    void shouldNotGenerateNewTokenWhenUserLookupFails() {

        var command = new RefreshTokenCommand(rawToken);

        when(hasher.hash(rawToken)).thenReturn(hashedToken);

        when(repository.findByTokenHashForUpdate(hashedToken))
                .thenReturn(Optional.of(refreshToken));

        when(userApi.findById(userId))
                .thenThrow(new RuntimeException("User not found"));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command)
        );

        // Old token was revoked before user lookup
        verify(repository).save(refreshToken);

        verifyNoInteractions(tokenGenerator, token);
    }

    @Test
    void shouldPropagateExceptionWhenNewTokenGenerationFails() {

        var command = new RefreshTokenCommand(rawToken);

        when(hasher.hash(rawToken)).thenReturn(hashedToken);

        when(repository.findByTokenHashForUpdate(hashedToken))
                .thenReturn(Optional.of(refreshToken));

        when(userApi.findById(userId)).thenReturn(user);

        when(tokenGenerator.generate())
                .thenThrow(new RuntimeException("Token generation failed"));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command)
        );

        verify(repository).save(refreshToken);

        verify(token, never()).generateAccessToken(any());

    }

    @Test
    void shouldPropagateExceptionWhenAccessTokenGenerationFails() {

        var command = new RefreshTokenCommand(rawToken);

        when(hasher.hash(rawToken)).thenReturn(hashedToken);

        when(repository.findByTokenHashForUpdate(hashedToken))
                .thenReturn(Optional.of(refreshToken));

        when(userApi.findById(userId)).thenReturn(user);

        when(tokenGenerator.generate())
                .thenReturn("new-refresh-token");

        when(hasher.hash("new-refresh-token"))
                .thenReturn("hashed-new-refresh-token");

        when(token.generateAccessToken(userId))
                .thenThrow(new RuntimeException("JWT generation failed"));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command)
        );

        // Only old token was saved
        verify(repository, times(1)).save(any(RefreshToken.class));
    }
}
