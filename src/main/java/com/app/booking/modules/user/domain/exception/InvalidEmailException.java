package com.app.booking.modules.user.domain.exception;

import com.app.booking.core.domain.exception.AppException;
import com.app.booking.modules.user.api.exception.UserError;

public class InvalidEmailException extends AppException {
    public InvalidEmailException() {
        super(UserError.INVALID_EMAIL);
    }
}
