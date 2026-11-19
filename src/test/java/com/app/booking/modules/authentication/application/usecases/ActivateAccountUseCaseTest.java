package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.modules.authentication.application.port.out.ActivationTokenStore;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.domain.exception.InvalidActivationLinkException;
import com.app.booking.modules.authentication.domain.exception.InvalidOrExpiredTokenException;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.domain.model.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ActivateAccountUseCaseTest {

    @Mock
    private ActivationTokenStore tokenStore;
    @Mock
    private UserApi userApi;
    @Mock
    private TokenHasher hasher;

    @InjectMocks
    private ActivateAccountUseCase useCase;

    @Test
    void shouldThrowWhenTokenIsNull() {
        assertThrows(InvalidActivationLinkException.class, () -> useCase.execute(null));

        verifyNoInteractions(tokenStore, userApi, hasher);
    }

    @Test
    void shouldThrowWhenTokenIsEmpty() {
        assertThrows(InvalidActivationLinkException.class, () -> useCase.execute(" "));

        verifyNoInteractions(tokenStore, userApi, hasher);
    }

    @Test
    void shouldThrowWhenTokenInvalidOrExpired() {
        String token = "activation-token";
        String tokenHash = "hashed-token";

        when(hasher.hash(token)).thenReturn(tokenHash);
        when(tokenStore.findByTokenHash(tokenHash)).thenReturn(Optional.empty());

        assertThrows(InvalidOrExpiredTokenException.class, () -> useCase.execute(token));

        verify(tokenStore, never()).deleteByTokenHash(any());
        verifyNoInteractions(userApi);

    }

    @Test
    void shouldActivateAccountWhenEmailIsNotVerified() {
        String token = "activate-token";
        String tokenHash = "token-hash";

        UUID userId = UUID.randomUUID();

        var user = new UserResult(
                userId,
                "test",
                "test@gmail.com",
                Role.USER,
                false,
                false
        );

        when(hasher.hash(token)).thenReturn(tokenHash);
        when(tokenStore.findByTokenHash(tokenHash)).thenReturn(Optional.of(userId));
        when(userApi.findById(userId)).thenReturn(user);

        String result = useCase.execute(token);


        assertEquals("Account has been verified", result);

        verify(userApi).setVerified(userId);
        verify(tokenStore).deleteByTokenHash(tokenHash);
    }

    @Test
    void shouldNotActivateAccountWhenAlreadyVerified() {
        String token = "activate-token";
        String tokenHash = "token-hash";

        UUID userId = UUID.randomUUID();

        var user = new UserResult(
                userId,
                "test",
                "test@gmail.com",
                Role.USER,
                true,
                false
        );

        when(hasher.hash(token)).thenReturn(tokenHash);
        when(tokenStore.findByTokenHash(tokenHash)).thenReturn(Optional.of(userId));
        when(userApi.findById(userId)).thenReturn(user);

        String result = useCase.execute(token);

        assertEquals("Account has been verified", result);

        verify(userApi, never()).setVerified(userId);
        verify(tokenStore).deleteByTokenHash(tokenHash);
    }
}
