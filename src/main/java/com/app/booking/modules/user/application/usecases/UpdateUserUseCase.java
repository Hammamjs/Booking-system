package com.app.booking.modules.user.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.api.exception.UserNotFoundException;
import com.app.booking.modules.user.application.command.UpdateUserCommand;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.repository.UserRepository;
import com.app.booking.modules.user.domain.valueObjects.Username;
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
        Optional<User> userExisting = this.repo.findById(command.id());

        if (userExisting.isEmpty()) {
            throw new UserNotFoundException();
        }

        var user = userExisting.get();

        user.changeUsername(new Username(command.username()));

        return UserResult.toResponse(user);
    }
}
