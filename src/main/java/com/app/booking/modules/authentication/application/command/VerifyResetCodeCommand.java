package com.app.booking.modules.authentication.application.command;

public record VerifyResetCodeCommand(
        String email,
        String code
) {
}
