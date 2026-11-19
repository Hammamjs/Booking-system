package com.app.booking.modules.user.api;

import com.app.booking.modules.user.api.command.CreateUserCommand;
import com.app.booking.modules.user.api.dtos.UserResult;

import java.util.UUID;

public interface UserApi {
    UserResult findByEmail(String email);

    UserResult findById(UUID id);

    boolean existsByEmail(String email);

    UserResult createUser(CreateUserCommand command);

    void setVerified(UUID userId);
}
