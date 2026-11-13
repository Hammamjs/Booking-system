package com.app.booking.modules.user.api.exception;

import com.app.booking.core.domain.exception.AppException;

public class UserNotFoundException extends AppException {
    public UserNotFoundException() {
        super(UserError.USER_NOT_FOUND);
    }
}
