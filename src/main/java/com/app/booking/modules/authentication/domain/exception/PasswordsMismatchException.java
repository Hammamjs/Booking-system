package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class PasswordsMismatchException extends AppException {
    public PasswordsMismatchException() {
        super(AuthenticationError.PASSWORDS_MISMATCH);
    }
}
