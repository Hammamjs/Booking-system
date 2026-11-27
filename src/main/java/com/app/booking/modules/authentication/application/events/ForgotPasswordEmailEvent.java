package com.app.booking.modules.authentication.application.events;

public record ForgotPasswordEmailEvent(
        String email,
        String username,
        String code,
        int expirationMinutes
) {
}
