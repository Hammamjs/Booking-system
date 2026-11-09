package com.app.booking.modules.user.application.services;

import com.app.booking.modules.user.api.UserModuleApi;
import com.app.booking.modules.user.application.command.UserResult;
import com.app.booking.modules.user.application.usecases.FindByIdUseCase;
import com.app.booking.modules.user.application.usecases.FindUserByEmailUseCase;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserModuleApiImpl implements UserModuleApi {

    private final FindUserByEmailUseCase findByEmail;
    private final FindByIdUseCase findById;

    public UserModuleApiImpl(FindUserByEmailUseCase findByEmail, FindByIdUseCase findById) {
        this.findByEmail = findByEmail;
        this.findById = findById;
    }


    @Override
    public UserResult findByEmail(String email) {
        return this.findByEmail.execute(email);
    }

    @Override
    public UserResult findById(UUID id) {
        return this.findById.execute(id);
    }
}
