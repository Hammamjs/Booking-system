package com.app.booking.modules.event.domain.exception;

import com.app.booking.core.domain.exception.AppException;
import com.app.booking.core.domain.exception.ErrorCode;

public class NullException extends AppException {
    public NullException(ErrorCode errorCode) {
        super(errorCode);
    }
}
