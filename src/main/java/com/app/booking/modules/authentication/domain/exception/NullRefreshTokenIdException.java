package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class NullRefreshTokenIdException extends AppException {
    public NullRefreshTokenIdException() {
        super(AuthenticationError.NULL_REFRESH_TOKEN_ID);
    }
}
