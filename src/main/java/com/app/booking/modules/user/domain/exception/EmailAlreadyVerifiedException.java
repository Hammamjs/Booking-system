package com.app.booking.modules.user.domain.exception;

import com.app.booking.core.domain.exception.AppException;
import com.app.booking.modules.user.api.exception.UserError;

public class EmailAlreadyVerifiedException extends AppException {
    public EmailAlreadyVerifiedException() {
        super(UserError.EMAIL_ALREADY_VERIFIED);
    }
}
