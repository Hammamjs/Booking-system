package com.app.booking.modules.user.infrastructure.api;

import com.app.booking.modules.user.api.UserApi;
import com.app.booking.modules.user.api.command.CreateUserCommand;
import com.app.booking.modules.user.api.dtos.UserResult;
import com.app.booking.modules.user.api.exception.UserNotFoundException;
import com.app.booking.modules.user.application.usecases.CreateUserUseCase;
import com.app.booking.modules.user.application.usecases.FindByIdUseCase;
import com.app.booking.modules.user.application.usecases.FindUserByEmailUseCase;
import com.app.booking.modules.user.domain.model.User;
import com.app.booking.modules.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserApiImpl implements UserApi {

    private final FindUserByEmailUseCase findByEmail;
    private final FindByIdUseCase findById;
    private final CreateUserUseCase create;
    private final UserRepository repository;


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

    @Transactional
    public void setVerified(UUID userId) {
        User user = repository.findById(userId).orElseThrow(UserNotFoundException::new);
        user.setEmailVerified();
        user.setEmailVerifiedAt(new Date());

        repository.save(user);
    }
}
