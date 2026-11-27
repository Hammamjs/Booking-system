package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.modules.authentication.application.command.VerifyResetCodeCommand;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.application.port.out.TokenStore;
import com.app.booking.modules.authentication.domain.exception.InvalidOrExpiredResetCodeException;
import com.app.booking.modules.authentication.domain.exception.InvalidOrExpiredTokenException;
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

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VerifyResetCodeUseCaseTest {

    private final String email = "test@gmail.com";
    private final String rawCode = "123456";
    private final String hashedCode = "hashed-reset-code";
    @Mock
    private UserApi userApi;
    @Mock
    private TokenStore tokenStore;
    @Mock
    private TokenHasher hasher;
    private VerifyResetCodeUseCase useCase;
    private UUID userId;
    private UserResult user;

    @BeforeEach
    void setup() {

        useCase = new VerifyResetCodeUseCase(
                userApi,
                tokenStore,
                hasher
        );

        userId = UUID.randomUUID();

        user = new UserResult(
                userId,
                "test",
                email,
                Role.USER,
                true,
                false,
                Instant.now()
        );
    }

    private VerifyResetCodeCommand command() {
        return new VerifyResetCodeCommand(email, rawCode);
    }

    private StoredToken pendingToken() {
        return new StoredToken(
                hashedCode,
                TokenStatus.PENDING
        );
    }

    private void mockValidRequest() {

        when(userApi.findByEmail(email))
                .thenReturn(user);

        when(tokenStore.findByUserId(userId))
                .thenReturn(Optional.of(pendingToken()));

        when(hasher.hash(rawCode))
                .thenReturn(hashedCode);
    }

    @Test
    void shouldVerifyResetCodeSuccessfully() {

        mockValidRequest();

        String result = useCase.execute(command());

        assertEquals("You can reset your password", result);

        verify(tokenStore).savedByUserId(
                argThat(token ->
                        token.tokenHash().equals(hashedCode)
                                && token.status() == TokenStatus.VERIFIED
                ),
                eq(userId),
                eq(Duration.ofMinutes(15))
        );

        verify(hasher).hash(rawCode);
    }

    @Test
    void shouldThrowWhenUserDoesNotExist() {

        when(userApi.findByEmail(email))
                .thenThrow(new RuntimeException("User not found"));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command())
        );

        verifyNoInteractions(tokenStore, hasher);
    }

    @Test
    void shouldThrowWhenResetTokenDoesNotExist() {

        when(userApi.findByEmail(email))
                .thenReturn(user);

        when(tokenStore.findByUserId(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidOrExpiredResetCodeException.class,
                () -> useCase.execute(command())
        );

        verifyNoInteractions(hasher);

        verify(tokenStore, never())
                .savedByUserId(any(), any(), any());
    }

    @Test
    void shouldThrowWhenResetCodeIsIncorrect() {

        when(userApi.findByEmail(email))
                .thenReturn(user);

        when(tokenStore.findByUserId(userId))
                .thenReturn(Optional.of(pendingToken()));

        when(hasher.hash(rawCode))
                .thenReturn("incorrect-hash");

        assertThrows(
                InvalidOrExpiredTokenException.class,
                () -> useCase.execute(command())
        );

        verify(tokenStore, never())
                .savedByUserId(any(), any(), any());
    }

    @Test
    void shouldThrowWhenTokenIsAlreadyVerified() {

        mockValidRequest();

        StoredToken verifiedToken = new StoredToken(
                hashedCode,
                TokenStatus.VERIFIED
        );

        when(tokenStore.findByUserId(userId))
                .thenReturn(Optional.of(verifiedToken));

        assertThrows(
                InvalidOrExpiredTokenException.class,
                () -> useCase.execute(command())
        );

        verify(tokenStore, never())
                .savedByUserId(any(), any(), any());
    }

    @Test
    void shouldNotVerifyTokenWhenHashingFails() {

        when(userApi.findByEmail(email))
                .thenReturn(user);

        when(tokenStore.findByUserId(userId))
                .thenReturn(Optional.of(pendingToken()));

        when(hasher.hash(rawCode))
                .thenThrow(new RuntimeException("Hashing failed"));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command())
        );

        verify(tokenStore, never())
                .savedByUserId(any(), any(), any());
    }

    @Test
    void shouldPropagateExceptionWhenSavingVerifiedTokenFails() {

        mockValidRequest();

        doThrow(new RuntimeException("Redis unavailable"))
                .when(tokenStore)
                .savedByUserId(
                        any(StoredToken.class),
                        eq(userId),
                        eq(Duration.ofMinutes(15))
                );

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command())
        );

        verify(tokenStore).savedByUserId(
                any(StoredToken.class),
                eq(userId),
                eq(Duration.ofMinutes(15))
        );
    }

    @Test
    void shouldSaveTokenWithVerifiedStatus() {

        mockValidRequest();

        useCase.execute(command());

        ArgumentCaptor<StoredToken> captor =
                ArgumentCaptor.forClass(StoredToken.class);

        verify(tokenStore).savedByUserId(
                captor.capture(),
                eq(userId),
                eq(Duration.ofMinutes(15))
        );

        StoredToken savedToken = captor.getValue();

        assertEquals(TokenStatus.VERIFIED, savedToken.status());

        assertEquals(hashedCode, savedToken.tokenHash());
    }

    @Test
    void shouldPreserveOriginalTokenHashWhenMarkingVerified() {

        mockValidRequest();

        useCase.execute(command());

        verify(tokenStore).savedByUserId(
                argThat(token ->
                        token.tokenHash().equals(hashedCode)
                ),
                eq(userId),
                any(Duration.class)
        );
    }
}
