package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class EmptyTokenHashException extends AppException {
    public EmptyTokenHashException() {
        super(AuthenticationError.EMPTY_TOKEN_HASH);
    }
}
