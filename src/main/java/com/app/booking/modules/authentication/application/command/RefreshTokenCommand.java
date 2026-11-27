package com.app.booking.modules.authentication.application.command;

import com.app.booking.modules.authentication.domain.exception.NullOrBlankRefreshTokenException;

public record RefreshTokenCommand(
        String rawToken
) {
    public RefreshTokenCommand {
        if (rawToken == null || rawToken.isBlank()) {
            throw new NullOrBlankRefreshTokenException();
        }
    }
}
