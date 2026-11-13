package com.app.booking.modules.user.api.exception;

import com.app.booking.core.domain.exception.AppException;

public class EmailNotVerifiedException extends AppException {
    public EmailNotVerifiedException() {
        super(UserError.EMAIL_NOT_VERIFIED);
    }
}
