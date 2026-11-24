package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.ErrorCategory;
import com.app.booking.core.domain.exception.ErrorCode;

public enum AuthenticationError implements ErrorCode {

    INVALID_CREDENTIAL(
            "INVALID_CREDENTIAL",
            "Invalid credentials",
            ErrorCategory.UNAUTHORIZED
    ),

    CREDENTIAL_NOT_FOUND(
            "CREDENTIAL_NOT_FOUND",
            "Credential not found",
            ErrorCategory.UNAUTHORIZED
    ),


    REQUIRED_CREDENTIAL_ID(
            "REQUIRED_CREDENTIAL_ID",
            "Credential id cannot be null",
            ErrorCategory.UNAUTHORIZED
    ),

    EMPTY_PASSWORD_HASH(
            "EMPTY_PASSWORD_HASH",
            "Password hash cannot be emtpy",
            ErrorCategory.UNAUTHORIZED
    ),

    PASSWORD_CHANGED_TOO_SOON(
            "PASSWORD_CHANGED_TOO_SOON",
            "Password updated in few minutes please wait 10min",
            ErrorCategory.UNAUTHORIZED
    ),

    EMPTY_TOKEN_HASH(
            "EMPTY_TOKEN_HASH",
            "Token hash cannot be empty",
            ErrorCategory.UNAUTHORIZED
    ),

    NULL_REFRESH_TOKEN_ID(
            "NULL_REFRESH_TOKEN_ID",
            "Refresh id cannot be null",
            ErrorCategory.UNAUTHORIZED
    ),


    INVALID_LINK_ACTIVATION(
            "INVALID_LINK_ACTIVATION",
            "Invalid activation link",
            ErrorCategory.VALIDATION
    ),

    TOKEN_REVOKED(
            "TOKEN_REVOKED",
            "Token has been revoked",
            ErrorCategory.VALIDATION
    ),
    TOKEN_EXPIRED(
            "TOKEN_EXPIRED",
            "Token has been expired",
            ErrorCategory.VALIDATION
    ),


    TOKEN_ALREADY_REVOKED(
            "TOKEN_ALREADY_REVOKED",
            "Token already revoked",
            ErrorCategory.VALIDATION
    ),

    INVALID_OR_EXPIRED_TOKEN("INVALID_OR_EXPIRED_TOKEN", "Invalid or expired token", ErrorCategory.VALIDATION),

    REFRESH_TOKEN_NOT_FOUND(
            "REFRESH_TOKEN_NOT_FOUND",
            "Refresh token not found",
            ErrorCategory.NOT_FOUND
    );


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
