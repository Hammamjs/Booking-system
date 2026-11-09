package com.app.booking.modules.user.application.usecases;

import com.app.booking.core.usecase.UseCase;
import com.app.booking.modules.user.application.command.CreateUserCommand;
import com.app.booking.modules.user.application.command.UserResult;
import com.app.booking.modules.user.domain.exception.EmailAlreadyExistException;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.repository.UserRepository;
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

        User newUser = new User();
        newUser.setUsername(command.username());
        newUser.setRole(command.role());
        newUser.setEmail(command.email());

        User savedUser = this.repo.save(newUser);

        return UserResult.toResponse(savedUser);
    }
}
