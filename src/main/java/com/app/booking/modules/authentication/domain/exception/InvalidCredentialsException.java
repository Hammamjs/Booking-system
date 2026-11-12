package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.exceptions.AppException;

public class InvalidCredentialsException extends AppException {
    public InvalidCredentialsException() {
        super(AuthenticationError.INVALID_CREDENTIAL);
    }
}
