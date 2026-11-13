package com.app.booking.modules.user.api.exception;

import com.app.booking.core.exceptions.AppException;

public class UserNotFoundException extends AppException {
    public UserNotFoundException() {
        super(UserError.USER_NOT_FOUND);
    }
}
