package com.app.booking.modules.user.application.usecases;

import com.app.booking.core.usecase.UseCase;
import com.app.booking.modules.user.application.command.UserResult;
import com.app.booking.modules.user.domain.exception.UserNotFoundException;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class FindUserByEmailUseCase implements UseCase<String, UserResult> {
    private final UserRepository repo;

    public FindUserByEmailUseCase(UserRepository repo) {
        this.repo = repo;
    }

    public UserResult execute(String email) {
        User user = this.repo.findByEmail(email).orElseThrow(UserNotFoundException::new);

        return UserResult.toResponse(user);
    }

}
