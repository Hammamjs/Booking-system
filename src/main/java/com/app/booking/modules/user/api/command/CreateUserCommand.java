package com.app.booking.modules.user.application.command;

import com.app.booking.modules.user.domain.model.Role;

public record CreateUserCommand(String email, String username, Role role) {
}
