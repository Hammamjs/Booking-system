package com.app.booking.modules.user.application.command;

import com.app.booking.modules.user.domain.model.Role;
import com.app.booking.modules.user.domain.model.User;

import java.util.UUID;

public record UserResult(
        UUID id,
        String username,
        String email,
        Role role,
        Boolean isDeleted
) {
    public static UserResult toResponse(User user) {
        return new UserResult(user.getId(), user.getUsername(), user.getEmail(), user.getRole(), user.isDeleted());
    }
}
