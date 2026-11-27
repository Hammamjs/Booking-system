package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.modules.authentication.application.command.UpdatePasswordCommand;
import com.app.booking.modules.authentication.domain.exception.CredentialNotFoundException;
import com.app.booking.modules.authentication.domain.exception.DifferentPasswordException;
import com.app.booking.modules.authentication.domain.exception.InvalidCredentialsException;
import com.app.booking.modules.authentication.domain.exception.PasswordChangedTooSoonException;
import com.app.booking.modules.authentication.domain.model.Credential;
import com.app.booking.modules.authentication.domain.repository.CredentialRepository;
import com.app.booking.modules.authentication.domain.valueObject.CredentialId;
import com.app.booking.modules.authentication.domain.valueObject.PasswordHash;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdatePasswordUseCaseTest {

    private final String currentPassword = "oldPassword123";
    private final String newPassword = "newPassword123";
    private final String oldPasswordHash = "hashed-old-password";
    private final String newPasswordHash = "hashed-new-password";
    @Mock
    private CredentialRepository credentialRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    private UpdatePasswordUseCase useCase;
    private UUID userId;
    private Credential credential;
    private Clock clock;

    @BeforeEach
    void setup() {

        Instant now = Instant.parse("2026-11-27T10:00:00Z");

        clock = Clock.fixed(now, ZoneOffset.UTC);

        useCase = new UpdatePasswordUseCase(
                credentialRepository,
                passwordEncoder
        );

        userId = UUID.randomUUID();

        // Password was changed one hour ago.
        // This avoids the 15-minute domain restriction.
        credential = Credential.reconstitute(
                CredentialId.generate(),
                userId,
                new PasswordHash(oldPasswordHash),
                now.minusSeconds(86400),
                now.minusSeconds(3600),
                now.minusSeconds(3600),
                clock
        );
    }

    private UpdatePasswordCommand command() {
        return new UpdatePasswordCommand(
                userId,
                currentPassword,
                newPassword
        );
    }

    @Test
    void shouldUpdatePasswordSuccessfully() {

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        when(passwordEncoder.matches(currentPassword, oldPasswordHash))
                .thenReturn(true);

        when(passwordEncoder.matches(newPassword, oldPasswordHash))
                .thenReturn(false);

        when(passwordEncoder.encode(newPassword))
                .thenReturn(newPasswordHash);

        String result = useCase.execute(command());

        assertEquals("Password updated successfully", result);

        assertEquals(
                newPasswordHash,
                credential.getPasswordHash().value()
        );

        assertEquals(
                clock.instant(),
                credential.getPasswordChangedAt()
        );

        verify(credentialRepository).findByUserId(userId);
        verify(passwordEncoder).matches(currentPassword, oldPasswordHash);
        verify(passwordEncoder).matches(newPassword, oldPasswordHash);
        verify(passwordEncoder).encode(newPassword);
        verify(credentialRepository).save(credential);
    }

    @Test
    void shouldThrowWhenCredentialDoesNotExist() {

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                CredentialNotFoundException.class,
                () -> useCase.execute(command())
        );

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(passwordEncoder, never()).encode(anyString());
        verify(credentialRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCurrentPasswordIsIncorrect() {

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        when(passwordEncoder.matches(currentPassword, oldPasswordHash))
                .thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> useCase.execute(command())
        );

        verify(passwordEncoder, never()).encode(anyString());
        verify(credentialRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenNewPasswordIsSameAsCurrentPassword() {

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        when(passwordEncoder.matches(currentPassword, oldPasswordHash))
                .thenReturn(true);

        when(passwordEncoder.matches(newPassword, oldPasswordHash))
                .thenReturn(true);

        assertThrows(
                DifferentPasswordException.class,
                () -> useCase.execute(command())
        );

        verify(passwordEncoder, never()).encode(anyString());
        verify(credentialRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenPasswordEncodingFails() {

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        when(passwordEncoder.matches(currentPassword, oldPasswordHash))
                .thenReturn(true);

        when(passwordEncoder.matches(newPassword, oldPasswordHash))
                .thenReturn(false);

        when(passwordEncoder.encode(newPassword))
                .thenThrow(new RuntimeException("Encoding failed"));

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command())
        );

        assertEquals(
                oldPasswordHash,
                credential.getPasswordHash().value()
        );

        verify(credentialRepository, never()).save(any());
    }

    @Test
    void shouldNotSaveWhenRepositoryFails() {

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        when(passwordEncoder.matches(currentPassword, oldPasswordHash))
                .thenReturn(true);

        when(passwordEncoder.matches(newPassword, oldPasswordHash))
                .thenReturn(false);

        when(passwordEncoder.encode(newPassword))
                .thenReturn(newPasswordHash);

        doThrow(new RuntimeException("Database error"))
                .when(credentialRepository)
                .save(credential);

        assertThrows(
                RuntimeException.class,
                () -> useCase.execute(command())
        );

        verify(credentialRepository).save(credential);
    }

    @Test
    void shouldThrowWhenPasswordWasRecentlyChanged() {

        Instant now = clock.instant();

        Credential recentlyChangedCredential = Credential.reconstitute(
                CredentialId.generate(),
                userId,
                new PasswordHash(oldPasswordHash),
                now.minusSeconds(3600),
                now,
                now.minusSeconds(300),
                clock
        );

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(recentlyChangedCredential));

        when(passwordEncoder.matches(currentPassword, oldPasswordHash))
                .thenReturn(true);

        when(passwordEncoder.matches(newPassword, oldPasswordHash))
                .thenReturn(false);

        when(passwordEncoder.encode(newPassword))
                .thenReturn(newPasswordHash);

        assertThrows(
                PasswordChangedTooSoonException.class,
                () -> useCase.execute(command())
        );

        verify(credentialRepository, never()).save(any());
    }

    @Test
    void shouldNotEncodeNewPasswordWhenCurrentPasswordIsInvalid() {

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        when(passwordEncoder.matches(currentPassword, oldPasswordHash))
                .thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> useCase.execute(command())
        );

        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void shouldNotSaveWhenNewPasswordMatchesCurrentPassword() {

        when(credentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        when(passwordEncoder.matches(currentPassword, oldPasswordHash))
                .thenReturn(true);

        when(passwordEncoder.matches(newPassword, oldPasswordHash))
                .thenReturn(true);

        assertThrows(
                DifferentPasswordException.class,
                () -> useCase.execute(command())
        );

        verify(credentialRepository, never()).save(any());
    }
}
