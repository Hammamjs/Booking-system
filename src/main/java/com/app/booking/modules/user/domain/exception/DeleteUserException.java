package com.app.booking.modules.user.domain.exception;

import com.app.booking.core.domain.exception.AppException;
import com.app.booking.modules.user.api.exception.UserError;

public class DeleteUserException extends AppException {
    public DeleteUserException() {
        super(UserError.DELETE_USER);
    }
}
