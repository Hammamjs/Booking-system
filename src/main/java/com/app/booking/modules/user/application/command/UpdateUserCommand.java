package com.app.booking.modules.user.application.command;

import java.util.UUID;

public record UpdateUserCommand(
        UUID id,
        String username
) {
}
