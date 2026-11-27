package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.BusinessException;

public class InvalidOrExpiredResetCodeException extends BusinessException {
    public InvalidOrExpiredResetCodeException() {
        super(AuthenticationError.RESET_CODE_INVALID_OR_EXPIRED);
    }
}
