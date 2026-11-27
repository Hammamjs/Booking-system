package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.application.command.UpdatePasswordCommand;
import com.app.booking.modules.authentication.domain.exception.CredentialNotFoundException;
import com.app.booking.modules.authentication.domain.exception.DifferentPasswordException;
import com.app.booking.modules.authentication.domain.exception.InvalidCredentialsException;
import com.app.booking.modules.authentication.domain.repository.CredentialRepository;
import com.app.booking.modules.authentication.domain.valueObject.PasswordHash;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional
public class UpdatePasswordUseCase implements UseCase<UpdatePasswordCommand, String> {
    private final CredentialRepository credentialRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public String execute(UpdatePasswordCommand command) {

        var credential = credentialRepository.findByUserId(command.userId()).orElseThrow(CredentialNotFoundException::new);

        var isMatch = passwordEncoder.matches(command.currentPassword(), credential.getPasswordHash().value());

        if (!isMatch) {
            throw new InvalidCredentialsException();
        }

        // Prevent using same current password
        if (passwordEncoder.matches(command.newPassword(), credential.getPasswordHash().value())) {
            throw new DifferentPasswordException();
        }

        String passwordHash = passwordEncoder.encode(command.newPassword());

        credential.changePassword(new PasswordHash(passwordHash));

        credentialRepository.save(credential);

        return "Password updated successfully";
    }
}
