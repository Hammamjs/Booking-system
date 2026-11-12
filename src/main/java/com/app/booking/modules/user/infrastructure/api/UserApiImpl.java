package com.app.booking.modules.user.infrastructure.api;

import com.app.booking.modules.user.api.UserModuleApi;
import com.app.booking.modules.user.api.command.CreateUserCommand;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.application.usecases.CreateUserUseCase;
import com.app.booking.modules.user.application.usecases.FindByIdUseCase;
import com.app.booking.modules.user.application.usecases.FindUserByEmailUseCase;
import com.app.booking.modules.user.domain.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserModuleApiImpl implements UserModuleApi {

    private final FindUserByEmailUseCase findByEmail;
    private final FindByIdUseCase findById;
    private final CreateUserUseCase create;
    private final UserRepository repository;

    public UserModuleApiImpl(FindUserByEmailUseCase findByEmail, FindByIdUseCase findById, UserRepository repository, CreateUserUseCase create) {
        this.findByEmail = findByEmail;
        this.findById = findById;
        this.repository = repository;
        this.create = create;
    }


    @Override
    public UserResult findByEmail(String email) {
        return this.findByEmail.execute(email);
    }

    @Override
    public UserResult findById(UUID id) {
        return this.findById.execute(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return this.repository.existsByEmail(email);
    }

    @Override
    public UserResult createUser(CreateUserCommand command) {
        return this.create.execute(command);
    }
}
