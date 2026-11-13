package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.ErrorCategory;
import com.app.booking.core.domain.exception.ErrorCode;

public enum AuthenticationError implements ErrorCode {
    INVALID_CREDENTIAL("INVALID_CREDENTIAL", "Invalid credentials", ErrorCategory.VALIDATION);

    private final String code, message;
    private final ErrorCategory category;

    AuthenticationError(String code, String message, ErrorCategory category) {
        this.code = code;
        this.message = message;
        this.category = category;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public ErrorCategory getCategory() {
        return category;
    }
}
