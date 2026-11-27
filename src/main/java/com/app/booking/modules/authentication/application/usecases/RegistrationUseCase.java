package com.app.booking.modules.authentication.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.authentication.application.command.RegistrationCommand;
import com.app.booking.modules.authentication.application.events.RegistrationCompleteEvent;
import com.app.booking.modules.authentication.application.port.out.ActivationTokenGenerator;
import com.app.booking.modules.authentication.application.port.out.TokenHasher;
import com.app.booking.modules.authentication.application.port.out.TokenStore;
import com.app.booking.modules.authentication.domain.model.Credential;
import com.app.booking.modules.authentication.domain.repository.CredentialRepository;
import com.app.booking.modules.authentication.domain.valueObject.PasswordHash;
import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.command.CreateUserCommand;
import com.app.booking.modules.user.api.exception.EmailAlreadyExistException;
import com.app.booking.modules.user.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RegistrationUseCase implements UseCase<RegistrationCommand, String> {
    private final UserApi userApi;

    private final PasswordEncoder passwordEncoder;

    private final CredentialRepository repository;
    private final TokenHasher tokenHasher;
    private final ActivationTokenGenerator tokenGenerator;
    private final TokenStore tokenStore;

    private final Clock clock;
    // publisher
    private final ApplicationEventPublisher eventPublisher;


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

        Credential credential = Credential.create(user.id(), new PasswordHash(passwordHash), clock);

        repository.save(credential);

        // generate raw token
        String rawToken = tokenGenerator.generate();

        // generate hash
        String hashKey = tokenHasher.hash(rawToken);

        // store it in Redis
        tokenStore.saveByTokenHash(hashKey, user.id(), Duration.ofHours(24));

        // we need to send mail to user
        // Registration email publisher
        eventPublisher.publishEvent(
                new RegistrationCompleteEvent(user.id(), user.email(), user.username(), rawToken, command.baseUrl())
        );

        return "Check inbox to activate the account";
    }
}
