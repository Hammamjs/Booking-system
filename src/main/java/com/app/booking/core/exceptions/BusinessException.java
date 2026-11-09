package com.app.booking.core.exceptions;

public class BusinessException extends AppException {
    BusinessException(ErrorCode errorCode) {
        super(errorCode);
    }
}
