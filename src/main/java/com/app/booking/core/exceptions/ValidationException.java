package com.app.booking.core.exceptions;

public class ValidationException extends AppException {
    public ValidationException(ErrorCode errorCode) {
        super(errorCode);
    }
}
