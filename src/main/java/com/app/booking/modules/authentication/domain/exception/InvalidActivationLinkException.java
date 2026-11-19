package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class InvalidActivationLinkException extends AppException {
    public InvalidActivationLinkException() {
        super(AuthenticationError.INVALID_LINK_ACTIVATION);
    }
}
