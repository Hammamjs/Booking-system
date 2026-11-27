package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class NullOrBlankRefreshTokenException extends AppException {
    public NullOrBlankRefreshTokenException() {
        super(AuthenticationError.NULL_OR_BLANK_TOKEN);
    }
}
