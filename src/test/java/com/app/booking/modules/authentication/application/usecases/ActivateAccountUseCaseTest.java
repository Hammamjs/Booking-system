package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.application.port.out.TokenStore;
import com.app.booking.modules.authentication.domain.exception.InvalidOrExpiredTokenException;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.domain.model.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivateAccountUseCaseTest {

    @Mock
    private TokenStore tokenStore;

    @Mock
    private UserApi userApi;

    @Mock
    private TokenHasher hasher;

    @InjectMocks
    private ActivateAccountUseCase useCase;

    @Test
    void shouldThrowWhenTokenIsNull() {
        assertThrows(
                InvalidOrExpiredTokenException.class,
                () -> useCase.execute(null)
        );

        verifyNoInteractions(tokenStore, userApi, hasher);
    }

    @Test
    void shouldThrowWhenTokenIsEmpty() {
        assertThrows(
                InvalidOrExpiredTokenException.class,
                () -> useCase.execute(" ")
        );

        verifyNoInteractions(tokenStore, userApi, hasher);
    }

    @Test
    void shouldThrowWhenTokenIsInvalidOrExpired() {
        String rawToken = "invalid-token";
        String tokenHash = "invalid-token-hash";

        when(hasher.hash(rawToken)).thenReturn(tokenHash);

        when(tokenStore.findByTokenHash(
                tokenHash
        )).thenReturn(Optional.empty());

        assertThrows(
                InvalidOrExpiredTokenException.class,
                () -> useCase.execute(rawToken)
        );

        verify(hasher).hash(rawToken);
        verify(tokenStore).findByTokenHash(
                tokenHash
        );

        verifyNoInteractions(userApi);

        verify(tokenStore, never()).deleteByTokenHash(any());
    }

    @Test
    void shouldActivateAccountWhenEmailIsNotVerified() {
        String rawToken = "raw-token";
        String tokenHash = "token-hash";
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

        when(hasher.hash(rawToken)).thenReturn(tokenHash);

        when(tokenStore.findByTokenHash(
                tokenHash
        )).thenReturn(Optional.of(userId));

        when(userApi.findById(userId)).thenReturn(user);

        String result = useCase.execute(rawToken);

        assertEquals("Account has been verified", result);

        verify(hasher).hash(rawToken);

        verify(tokenStore).findByTokenHash(
                tokenHash
        );

        verify(userApi).findById(userId);
        verify(userApi).setVerified(userId);

        verify(tokenStore).deleteByTokenHash(
                tokenHash
        );
    }

    @Test
    void shouldNotActivateAccountWhenAlreadyVerified() {
        String rawToken = "raw-token";
        String tokenHash = "token-hash";
        UUID userId = UUID.randomUUID();

        var user = new UserResult(
                userId,
                "test",
                "test@gmail.com",
                Role.USER,
                true,
                false,
                Instant.now()
        );

        when(hasher.hash(rawToken)).thenReturn(tokenHash);

        when(tokenStore.findByTokenHash(
                tokenHash
        )).thenReturn(Optional.of(userId));

        when(userApi.findById(userId)).thenReturn(user);

        String result = useCase.execute(rawToken);

        assertEquals("Account has been verified", result);

        verify(hasher).hash(rawToken);

        verify(userApi).findById(userId);
        verify(userApi, never()).setVerified(userId);

        verify(tokenStore).deleteByTokenHash(
                tokenHash
        );
    }
}
