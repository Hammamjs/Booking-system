package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.application.command.LoginCommand;
import com.app.booking.modules.authentication.domain.repository.CredentialRepository;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.exception.EmailNotVerifiedException;
import com.app.booking.modules.user.api.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class LoginUseCase implements UseCase<LoginCommand, String> {

    private final UserApi userApi;
    private final CredentialRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public String execute(LoginCommand command) {
        var user = userApi.findByEmail(command.email());

        if (user == null) {
            throw new UserNotFoundException();
        }

        if (!user.isEmailVerified()) {
            throw new EmailNotVerifiedException();
        }

        var credential = repository.findByUserId(user.id());

        if (credential.isEmpty()) {
            throw new Error("Something went wrong");
        }

        boolean isMatch = passwordEncoder.matches(command.password(), credential.get().getPasswordHash());


        return "";
    }

}
