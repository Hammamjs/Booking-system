package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.ValidationException;

public class RefreshTokenNotFoundException extends ValidationException {
    public RefreshTokenNotFoundException() {
        super(AuthenticationError.REFRESH_TOKEN_NOT_FOUND);
    }
}
