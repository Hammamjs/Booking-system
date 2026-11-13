package com.app.booking.modules.user.api.exception;

import com.app.booking.core.domain.exception.ErrorCategory;
import com.app.booking.core.domain.exception.ErrorCode;

public enum UserError implements ErrorCode {
    USER_NOT_FOUND("USER_NOT_FOUND", "User not found", ErrorCategory.NOT_FOUND),

    EMAIL_NOT_VERIFIED("EMAIL_NOT_VERIFIED", "Email not verified", ErrorCategory.FORBIDDEN),

    EMAIL_ALREADY_EXISTS("EMAIL_ALREADY_EXISTS", "Email already exists", ErrorCategory.CONFLICT);

    private final String message, code;
    private final ErrorCategory category;

    UserError(String code, String message, ErrorCategory category) {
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
