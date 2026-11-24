package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class RefreshTokenAlreadyRevokedException extends AppException {
    public RefreshTokenAlreadyRevokedException() {
        super(AuthenticationError.TOKEN_ALREADY_REVOKED);
    }
}
