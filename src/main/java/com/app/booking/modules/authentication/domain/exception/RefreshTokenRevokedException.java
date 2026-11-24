package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class RefreshTokenRevokedException extends AppException {
    public RefreshTokenRevokedException() {
        super(AuthenticationError.TOKEN_REVOKED);
    }
}
