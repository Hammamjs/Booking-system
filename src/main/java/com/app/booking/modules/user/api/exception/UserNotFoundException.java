package com.app.booking.modules.user.api.exception;

import com.app.booking.core.exceptions.AppException;
import com.app.booking.core.exceptions.ErrorCode;

public class UserNotFoundException extends AppException {
    public UserNotFoundException() {
        super(ErrorCode.USER_NOT_FOUND);
    }
}
