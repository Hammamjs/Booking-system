package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.exceptions.ErrorCode;

public enum AuthenticationError implements ErrorCode {
    INVALID_CREDENTIAL("INVALID_CREDENTIAL", "Invalid credentials");

    private final String code, message;

    AuthenticationError(String code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }

}
