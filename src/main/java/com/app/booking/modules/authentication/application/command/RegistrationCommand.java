package com.app.booking.modules.authentication.application.command;

public record RegistrationCommand(
        String username,
        String email,
        String passwordHash,
        String baseUrl
) {
}
