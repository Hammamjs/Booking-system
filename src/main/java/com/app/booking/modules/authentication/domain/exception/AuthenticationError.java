package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.ErrorCategory;
import com.app.booking.core.domain.exception.ErrorCode;

public enum AuthenticationError implements ErrorCode {

    // Authentication
    INVALID_CREDENTIAL(
            "INVALID_CREDENTIAL",
            "Invalid credentials",
            ErrorCategory.UNAUTHORIZED
    ),

    CREDENTIAL_NOT_FOUND(
            "CREDENTIAL_NOT_FOUND",
            "Invalid credentials",
            ErrorCategory.UNAUTHORIZED
    ),

    // Internal state errors
    REQUIRED_CREDENTIAL_ID(
            "REQUIRED_CREDENTIAL_ID",
            "Credential id cannot be null",
            ErrorCategory.INTERNAL
    ),

    EMPTY_PASSWORD_HASH(
            "EMPTY_PASSWORD_HASH",
            "Password hash cannot be empty",
            ErrorCategory.INTERNAL
    ),

    EMPTY_TOKEN_HASH(
            "EMPTY_TOKEN_HASH",
            "Token hash cannot be empty",
            ErrorCategory.INTERNAL
    ),

    NULL_REFRESH_TOKEN_ID(
            "NULL_REFRESH_TOKEN_ID",
            "Refresh token id cannot be null",
            ErrorCategory.INTERNAL
    ),

    // Password business rules
    PASSWORD_CHANGED_TOO_SOON(
            "PASSWORD_CHANGED_TOO_SOON",
            "Password was recently changed. Please wait 10 minutes.",
            ErrorCategory.VALIDATION
    ),

    REPEAT_CURRENT_PASSWORD(
            "REPEAT_CURRENT_PASSWORD",
            "New password must be different from current password",
            ErrorCategory.VALIDATION
    ),

    PASSWORDS_MISMATCH(
            "PASSWORDS_MISMATCH",
            "Passwords mismatch",
            ErrorCategory.VALIDATION
    ),

    // Token errors
    NULL_OR_BLANK_TOKEN(
            "NULL_OR_BLANK_TOKEN",
            "Token cannot be empty",
            ErrorCategory.BAD_REQUEST
    ),

    INVALID_LINK_ACTIVATION(
            "INVALID_LINK_ACTIVATION",
            "Invalid activation link",
            ErrorCategory.BAD_REQUEST
    ),

    TOKEN_REVOKED(
            "TOKEN_REVOKED",
            "Token has been revoked",
            ErrorCategory.UNAUTHORIZED
    ),

    TOKEN_EXPIRED(
            "TOKEN_EXPIRED",
            "Token has expired",
            ErrorCategory.UNAUTHORIZED
    ),

    INVALID_OR_EXPIRED_TOKEN(
            "INVALID_OR_EXPIRED_TOKEN",
            "Invalid or expired token",
            ErrorCategory.UNAUTHORIZED
    ),

    REFRESH_TOKEN_NOT_FOUND(
            "REFRESH_TOKEN_NOT_FOUND",
            "Refresh token not found",
            ErrorCategory.UNAUTHORIZED
    ),

    TOKEN_ALREADY_REVOKED(
            "TOKEN_ALREADY_REVOKED",
            "Token already revoked",
            ErrorCategory.CONFLICT
    ),

    // reset password business rule

    RESET_CODE_INVALID_OR_EXPIRED(
            "RESET_CODE_INVALID_OR_EXPIRED",
            "Code invalid or expired",
            ErrorCategory.CONFLICT
    ),

    // authorization
    FORBIDDEN("FORBIDDEN", "User not allowed to perform this action", ErrorCategory.FORBIDDEN);


    private final String code;
    private final String message;
    private final ErrorCategory category;

    AuthenticationError(
            String code,
            String message,
            ErrorCategory category
    ) {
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
