package com.app.booking.modules.authentication.domain.valueObject;

import com.app.booking.modules.authentication.domain.exception.NullRefreshTokenIdException;

import java.util.UUID;

public record RefreshTokenId(UUID value) {
    public RefreshTokenId {
        if (value == null) {
            throw new NullRefreshTokenIdException();
        }
    }

    public static RefreshTokenId generate() {
        return new RefreshTokenId(UUID.randomUUID());
    }
}
