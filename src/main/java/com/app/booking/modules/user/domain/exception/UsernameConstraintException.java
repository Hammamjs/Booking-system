package com.app.booking.modules.user.domain.exception;

import com.app.booking.core.domain.exception.AppException;
import com.app.booking.modules.user.api.exception.UserError;

public class UsernameConstraintException extends AppException {
    public UsernameConstraintException() {
        super(UserError.USERNAME_CONSTRAINT);
    }
}
