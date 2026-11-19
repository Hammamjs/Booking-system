package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class RefreshTokenNotFoundException extends AppException {
    public RefreshTokenNotFoundException() {
        super(AuthenticationError.REFRESH_TOKEN_NOT_FOUND);
    }
}
