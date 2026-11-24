package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class RefreshTokenExpiredException extends AppException {
    public RefreshTokenExpiredException() {
        super(AuthenticationError.TOKEN_EXPIRED);
    }
}
