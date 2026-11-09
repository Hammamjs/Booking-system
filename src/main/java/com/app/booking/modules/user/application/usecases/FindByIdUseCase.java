package com.app.booking.modules.user.application.usecases;

import com.app.booking.core.usecase.UseCase;
import com.app.booking.modules.user.application.command.UserResult;
import com.app.booking.modules.user.domain.exception.UserNotFoundException;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class FindByIdUseCase implements UseCase<UUID, UserResult> {

    private final UserRepository repo;

    public FindByIdUseCase(UserRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserResult execute(UUID id) {
        User user = this.repo.findById(id).orElseThrow(UserNotFoundException::new);

        return UserResult.toResponse(user);
    }

}
