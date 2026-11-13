package com.app.booking.core.domain.exception;

public class BusinessException extends AppException {
    BusinessException(ErrorCode errorCode) {
        super(errorCode);
    }
}
