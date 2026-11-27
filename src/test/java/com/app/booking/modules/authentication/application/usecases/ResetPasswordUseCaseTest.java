package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.modules.authentication.application.command.ResetPasswordCommand;
import com.app.booking.modules.authentication.application.port.out.TokenStore;
import com.app.booking.modules.authentication.domain.exception.InvalidCredentialsException;
import com.app.booking.modules.authentication.domain.exception.InvalidOrExpiredResetCodeException;
import com.app.booking.modules.authentication.domain.model.Credential;
import com.app.booking.modules.authentication.domain.model.StoredToken;
import com.app.booking.modules.authentication.domain.model.TokenStatus;
import com.app.booking.modules.authentication.domain.repository.CredentialRepository;
import com.app.booking.modules.authentication.domain.valueObject.CredentialId;
import com.app.booking.modules.authentication.domain.valueObject.PasswordHash;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.dtos.UserResult;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResetPasswordUseCaseTest {

    private final String email = "test@gmail.com";
    private final String newPassword = "newPassword123";
    private final String encodedPassword = "encoded-new-password";
    @Mock
    private UserApi userApi;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private CredentialRepository credentialRepository;
    @Mock
    private TokenStore tokenStore;
    private ResetPasswordUseCase useCase;
    private UUID userId;
    private UserResult user;
    private Credential credential;
    private Clock clock;

    @BeforeEach
    void setup() {

        Instant now = Instant.parse("2026-11-27T10:00:00Z");

        clock = Clock.fixed(now, ZoneOffset.UTC);

        useCase = new ResetPasswordUseCase(
                userApi,
                passwordEncoder,
                credentialRepository,
                tokenStore
        );

        userId = UUID.randomUUID();

        user = new UserResult(
                userId,
                "test",
                email,
                Role.USER,
                true,
                false,
                null
        );

        // Simulate an existing credential.
        // Its last password change was one hour ago.
        credential = Credential.reconstitute(
                CredentialId.generate(),
                userId,
                new PasswordHash("old-password-hash"),
                now.minusSeconds(86400),
                now.minusSeconds(3600),
                now.minusSeconds(3600),
                clock
        );
    }

    private StoredToken verifiedToken() {
        return new StoredToken(
                "hashed-reset-code",
                TokenStatus.VERIFIED
        );
    }

    private void mockValidResetRequest() {

        when(userApi.findByEmail(email)).thenReturn(user);

        when(tokenStore.findByUserId(userId))
                .thenReturn(Optional.of(verifiedToken()));
    }

    @Test
    void shouldResetPasswordSuccessfully() {

        var command = new ResetPasswordCommand(email, newPassword);

        mockValidResetRequest();

        when(passwordEncoder.encode(newPassword))
                .thenReturn(encodedPassword);

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        String result = useCase.execute(command);

        assertEquals("Password reset successfully", result);

        assertEquals(
                encodedPassword,
                credential.getPasswordHash().value()
        );

        assertEquals(clock.instant(), credential.getPasswordChangedAt());

        verify(credentialRepository).save(credential);

        verify(tokenStore).deleteByUserId(userId);

        verify(passwordEncoder).encode(newPassword);
    }

    @Test
    void shouldThrowWhenResetTokenDoesNotExist() {

        var command = new ResetPasswordCommand(email, newPassword);

        when(userApi.findByEmail(email)).thenReturn(user);

        when(tokenStore.findByUserId(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidOrExpiredResetCodeException.class,
                () -> useCase.execute(command)
        );

        verifyNoInteractions(passwordEncoder, credentialRepository);

        verify(tokenStore, never()).deleteByUserId(any());
    }

    @Test
    void shouldThrowWhenResetTokenIsNotVerified() {

        var command = new ResetPasswordCommand(email, newPassword);

        StoredToken pendingToken = new StoredToken(
                "hashed-reset-code",
                TokenStatus.PENDING
        );

        when(userApi.findByEmail(email)).thenReturn(user);

        when(tokenStore.findByUserId(userId))
                .thenReturn(Optional.of(pendingToken));

        assertThrows(
                InvalidOrExpiredResetCodeException.class,
                () -> useCase.execute(command)
        );

        verifyNoInteractions(passwordEncoder, credentialRepository);

        verify(tokenStore, never()).deleteByUserId(any());
    }

    @Test
    void shouldThrowWhenCredentialDoesNotExist() {

        var command = new ResetPasswordCommand(email, newPassword);

        mockValidResetRequest();

        when(passwordEncoder.encode(newPassword))
                .thenReturn(encodedPassword);

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> useCase.execute(command)
        );

        verify(credentialRepository, never()).save(any());

        verify(tokenStore, never()).deleteByUserId(any());
    }

    @Test
    void shouldNotSavePasswordWhenPasswordEncodingFails() {

        var command = new ResetPasswordCommand(email, newPassword);

        mockValidResetRequest();

        when(passwordEncoder.encode(newPassword))
                .thenThrow(new RuntimeException("Encoding failed"));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command)
        );

        verify(credentialRepository, never()).findByUserId(any());

        verify(credentialRepository, never()).save(any());

        verify(tokenStore, never()).deleteByUserId(any());
    }

    @Test
    void shouldNotDeleteTokenWhenCredentialSaveFails() {

        var command = new ResetPasswordCommand(email, newPassword);

        mockValidResetRequest();

        when(passwordEncoder.encode(newPassword))
                .thenReturn(encodedPassword);

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        doThrow(new RuntimeException("Database error"))
                .when(credentialRepository)
                .save(credential);

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command)
        );

        verify(credentialRepository).save(credential);

        verify(tokenStore, never()).deleteByUserId(any());
    }

    @Test
    void shouldPropagateExceptionWhenUserDoesNotExist() {

        var command = new ResetPasswordCommand(
                "unknown@gmail.com",
                newPassword
        );

        when(userApi.findByEmail("unknown@gmail.com"))
                .thenThrow(new RuntimeException("User not found"));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command)
        );

        verifyNoInteractions(
                passwordEncoder,
                credentialRepository,
                tokenStore
        );
    }

    @Test
    void shouldDeleteTokenOnlyAfterPasswordIsSaved() {

        var command = new ResetPasswordCommand(email, newPassword);

        mockValidResetRequest();

        when(passwordEncoder.encode(newPassword))
                .thenReturn(encodedPassword);

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        useCase.execute(command);

        var order = inOrder(credentialRepository, tokenStore);

        order.verify(credentialRepository).save(credential);

        order.verify(tokenStore).deleteByUserId(userId);
    }
}
