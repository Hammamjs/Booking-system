package com.app.booking.modules.authentication.api;

import com.app.booking.core.domain.exception.AppException;
import com.app.booking.modules.authentication.domain.exception.AuthenticationError;

public class ForbiddenException extends AppException {
    public ForbiddenException() {
        super(AuthenticationError.FORBIDDEN);
    }
}
