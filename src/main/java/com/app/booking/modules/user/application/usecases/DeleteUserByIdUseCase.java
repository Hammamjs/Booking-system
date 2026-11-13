package com.app.booking.modules.user.application.usecases;

import com.app.booking.core.application.usecase.UseCase;
import com.app.booking.modules.user.api.exception.UserNotFoundException;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class DeleteUserByIdUseCase implements UseCase<UUID, Void> {
    private final UserRepository repo;

    DeleteUserByIdUseCase(UserRepository repo) {
        this.repo = repo;
    }


    @Override
    @Transactional
    public Void execute(UUID id) {
        User existingUser = this.repo
                .findById(id)
                .orElseThrow(UserNotFoundException::new);

        if (existingUser.isDeleted()) {
            return null;
        }


        existingUser.setDeleted(true);
        existingUser.setDeletedAt(Instant.now());

        this.repo.save(existingUser);

        return null;
    }
}
