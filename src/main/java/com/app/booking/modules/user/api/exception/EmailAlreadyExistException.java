package com.app.booking.modules.user.api.exception;

import com.app.booking.core.exceptions.AppException;

public class EmailAlreadyExistException extends AppException {
    public EmailAlreadyExistException() {
        super(UserError.EMAIL_ALREADY_EXISTS);
    }
}
