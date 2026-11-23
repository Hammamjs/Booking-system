package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class PasswordChangedTooSoonException extends AppException {
    public PasswordChangedTooSoonException() {
        super(AuthenticationError.PASSWORD_CHANGED_TOO_SOON);
    }
}
