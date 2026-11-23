package com.app.booking.modules.user.domain.exception;

import com.app.booking.core.domain.exception.AppException;
import com.app.booking.modules.user.api.exception.UserError;

public class EmptyEmailException extends AppException {
    public EmptyEmailException() {
        super(UserError.EMPTY_EMAIL);
    }
}
