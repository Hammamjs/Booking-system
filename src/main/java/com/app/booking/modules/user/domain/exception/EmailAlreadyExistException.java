package com.app.booking.modules.user.domain.exception;

import com.app.booking.core.exceptions.AppException;
import com.app.booking.core.exceptions.ErrorCode;

public class EmailAlreadyExistException extends AppException {
    public EmailAlreadyExistException() {
        super(ErrorCode.EMAIL_ALREADY_EXISTS);
    }
}
