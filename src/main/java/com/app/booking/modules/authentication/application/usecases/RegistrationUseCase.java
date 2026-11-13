package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.application.command.RegistrationCommand;
import com.app.booking.modules.authentication.domain.model.Credential;
import com.app.booking.modules.authentication.domain.repository.CredentialRepository;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.command.CreateUserCommand;
import com.app.booking.modules.user.api.exception.EmailAlreadyExistException;
import com.app.booking.modules.user.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RegistrationUseCase implements UseCase<RegistrationCommand, String> {
    private final UserApi userApi;
    private final CredentialRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public String execute(RegistrationCommand command) {

        boolean isUserExisting = userApi.existsByEmail(command.email());

        if (isUserExisting) {
            throw new EmailAlreadyExistException();
        }

        CreateUserCommand createCommand = new CreateUserCommand(
                command.email(),
                command.username(),
                Role.USER
        );
        var user = userApi.createUser(createCommand);

        String passwordHash = passwordEncoder.encode(command.passwordHash());

        Credential credential = new Credential(user.id(), passwordHash);

        repository.save(credential);

        return "User created successfully";
    }
}
