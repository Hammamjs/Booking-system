package com.app.booking.modules.authentication.domain.model;

public record StoredToken(
        String tokenHash,
        TokenStatus status
) {
}
