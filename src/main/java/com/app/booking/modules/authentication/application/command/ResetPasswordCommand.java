package com.app.booking.modules.authentication.application.command;

public record ResetPasswordCommand(
        String email,
        String newPassword
) {
}
