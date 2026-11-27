package com.app.booking.modules.authentication.application.command;

import java.util.UUID;

public record UpdatePasswordCommand(
        UUID userId,
        String currentPassword,
        String newPassword
) {
}
