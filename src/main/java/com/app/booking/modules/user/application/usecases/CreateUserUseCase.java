package com.app.booking.modules.user.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.user.api.command.CreateUserCommand;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.api.exception.EmailAlreadyExistException;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.repository.UserRepository;
import com.app.booking.modules.user.domain.valueObjects.Email;
import com.app.booking.modules.user.domain.valueObjects.Username;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CreateUserUseCase implements UseCase<CreateUserCommand, UserResult> {
    private final UserRepository repo;

    public CreateUserUseCase(UserRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserResult execute(CreateUserCommand command) {
        Optional<User> userExists = this.repo.findByEmail(command.email());

        if (userExists.isPresent()) {
            throw new EmailAlreadyExistException();
        }

        User newUser = User.create(new Username(command.username()), new Email(command.email()), command.role());

        User savedUser = this.repo.save(newUser);

        return UserResult.toResponse(savedUser);
    }
}
