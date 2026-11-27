package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.application.command.ResetPasswordCommand;
import com.app.booking.modules.authentication.application.port.out.TokenStore;
import com.app.booking.modules.authentication.domain.exception.InvalidCredentialsException;
import com.app.booking.modules.authentication.domain.exception.InvalidOrExpiredResetCodeException;
import com.app.booking.modules.authentication.domain.model.StoredToken;
import com.app.booking.modules.authentication.domain.model.TokenStatus;
import com.app.booking.modules.authentication.domain.repository.CredentialRepository;
import com.app.booking.modules.authentication.domain.valueObject.PasswordHash;
import com.app.booking.modules.user.api.UserApi;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
@RequiredArgsConstructor
public class ResetPasswordUseCase implements UseCase<ResetPasswordCommand, String> {

    private final UserApi userApi;
    private final PasswordEncoder passwordEncoder;
    private final CredentialRepository credentialRepository;
    private final TokenStore tokenStore;

    @Override
    public String execute(ResetPasswordCommand command) {

        var user = userApi.findByEmail(command.email());

        StoredToken storedToken = tokenStore.findByUserId(user.id()).orElseThrow(InvalidOrExpiredResetCodeException::new);

        if (storedToken.status() != TokenStatus.VERIFIED) {
            throw new InvalidOrExpiredResetCodeException();
        }

        String passwordHash = passwordEncoder.encode(command.newPassword());

        var credential = credentialRepository.findByUserId(user.id()).orElseThrow(InvalidCredentialsException::new);

        credential.changePassword(new PasswordHash(passwordHash));

        credentialRepository.save(credential);

        // remove key
        tokenStore.deleteByUserId(user.id());
        
        return "Password reset successfully";
    }
}
