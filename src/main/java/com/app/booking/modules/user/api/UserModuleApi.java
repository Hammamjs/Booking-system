package com.app.booking.modules.user.api;

import com.app.booking.modules.user.application.command.UserResult;

import java.util.UUID;

public interface UserModuleApi {
    UserResult findByEmail(String email);

    UserResult findById(UUID id);
}
