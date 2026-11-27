package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.modules.authentication.application.command.LogoutCommand;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.domain.model.RefreshToken;
import com.app.booking.modules.authentication.domain.repository.RefreshTokenRepository;
import com.app.booking.modules.authentication.domain.valueObject.TokenHash;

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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogoutUseCaseTest {

    private final String rawToken = "raw-refresh-token";
    private final String hashedToken = "hashed-refresh-token";
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private TokenHasher hasher;
    private LogoutUseCase useCase;
    private UUID userId;
    private Clock clock;
    private RefreshToken refreshToken;

    @BeforeEach
    void setup() {

        Instant now = Instant.parse("2026-11-27T10:00:00Z");

        clock = Clock.fixed(now, ZoneOffset.UTC);

        useCase = new LogoutUseCase(
                refreshTokenRepository,
                hasher,
                clock
        );

        userId = UUID.randomUUID();

        refreshToken = RefreshToken.create(
                userId,
                new TokenHash(hashedToken),
                clock
        );
    }

    private LogoutCommand command(String token) {
        return new LogoutCommand(token);
    }

    @Test
    void shouldLogoutSuccessfully() {

        when(hasher.hash(rawToken))
                .thenReturn(hashedToken);

        when(refreshTokenRepository.findByTokenHash(hashedToken))
                .thenReturn(Optional.of(refreshToken));

        Void result = useCase.execute(command(rawToken));

        assertNull(result);

        assertNotNull(refreshToken.getRevokedAt());

        assertEquals(clock.instant(), refreshToken.getRevokedAt());

        verify(hasher).hash(rawToken);

        verify(refreshTokenRepository).findByTokenHash(hashedToken);

        verify(refreshTokenRepository).save(refreshToken);
    }

    @Test
    void shouldReturnWhenRefreshTokenIsNull() {

        Void result = useCase.execute(command(null));

        assertNull(result);

        verifyNoInteractions(hasher, refreshTokenRepository);
    }

    @Test
    void shouldReturnWhenRefreshTokenIsBlank() {

        Void result = useCase.execute(command("   "));

        assertNull(result);

        verifyNoInteractions(hasher, refreshTokenRepository);
    }

    @Test
    void shouldNotRevokeWhenRefreshTokenDoesNotExist() {

        when(hasher.hash(rawToken))
                .thenReturn(hashedToken);

        when(refreshTokenRepository.findByTokenHash(hashedToken))
                .thenReturn(Optional.empty());

        Void result = useCase.execute(command(rawToken));

        assertNull(result);

        verify(refreshTokenRepository, never()).save(any());

    }

    @Test
    void shouldNotSaveWhenRefreshTokenIsAlreadyRevoked() {

        refreshToken.revoke(clock);

        when(hasher.hash(rawToken))
                .thenReturn(hashedToken);

        when(refreshTokenRepository.findByTokenHash(hashedToken))
                .thenReturn(Optional.of(refreshToken));

        Void result = useCase.execute(command(rawToken));

        assertNull(result);

        verify(refreshTokenRepository, never()).save(any());

    }

    @Test
    void shouldPropagateExceptionWhenHashingFails() {

        when(hasher.hash(rawToken))
                .thenThrow(new RuntimeException("Hashing failed"));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command(rawToken))
        );

        verify(refreshTokenRepository, never()).findByTokenHash(any());

        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void shouldPropagateExceptionWhenRepositoryLookupFails() {

        when(hasher.hash(rawToken))
                .thenReturn(hashedToken);

        when(refreshTokenRepository.findByTokenHash(hashedToken))
                .thenThrow(new RuntimeException("Database unavailable"));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command(rawToken))
        );

        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void shouldPropagateExceptionWhenSavingRevokedTokenFails() {

        when(hasher.hash(rawToken))
                .thenReturn(hashedToken);

        when(refreshTokenRepository.findByTokenHash(hashedToken))
                .thenReturn(Optional.of(refreshToken));

        doThrow(new RuntimeException("Database error"))
                .when(refreshTokenRepository)
                .save(refreshToken);

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command(rawToken))
        );

        assertNotNull(refreshToken.getRevokedAt());

        verify(refreshTokenRepository).save(refreshToken);
    }

    @Test
    void shouldNotChangeRevocationTimestampWhenAlreadyRevoked() {

        Instant revokedAt = clock.instant();

        refreshToken.revoke(clock);

        when(hasher.hash(rawToken))
                .thenReturn(hashedToken);

        when(refreshTokenRepository.findByTokenHash(hashedToken))
                .thenReturn(Optional.of(refreshToken));

        useCase.execute(command(rawToken));

        assertEquals(revokedAt, refreshToken.getRevokedAt());

        verify(refreshTokenRepository, never()).save(any());
    }
}
