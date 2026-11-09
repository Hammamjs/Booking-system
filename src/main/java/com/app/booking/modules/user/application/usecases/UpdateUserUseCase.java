package com.app.booking.modules.user.application.usecases;

import com.app.booking.core.usecase.UseCase;
import com.app.booking.modules.user.application.command.UpdateUserCommand;
import com.app.booking.modules.user.application.command.UserResult;
import com.app.booking.modules.user.domain.exception.UserNotFoundException;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UpdateUserUseCase implements UseCase<UpdateUserCommand, UserResult> {
    private final UserRepository repo;

    public UpdateUserUseCase(UserRepository repo) {
        this.repo = repo;
    }

    @Transactional
    @Override
    public UserResult execute(UpdateUserCommand command) {
        Optional<User> user = this.repo.findById(command.id());

        if (user.isEmpty()) {
            throw new UserNotFoundException();
        }

        user.get().setUsername(command.username());

        return UserResult.toResponse(user.get());
    }
}
