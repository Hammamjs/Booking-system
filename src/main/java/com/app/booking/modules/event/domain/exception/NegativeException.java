package com.app.booking.modules.event.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class NegativeException extends AppException {
    public NegativeException() {
        super(EventError.NEGATIVE_VALUE);
    }
}
