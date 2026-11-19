package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class InvalidOrExpiredTokenException extends AppException {
    public InvalidOrExpiredTokenException() {
        super(AuthenticationError.INVALID_OR_EXPIRED_TOKEN);
    }
}
