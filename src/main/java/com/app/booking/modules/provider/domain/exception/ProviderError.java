package com.app.booking.modules.provider.domain.exception;

import com.app.booking.core.domain.exception.ErrorCategory;
import com.app.booking.core.domain.exception.ErrorCode;

public enum ProviderError implements ErrorCode {
    NULL_PROVIDER_ID("NULL_PROVIDER_ID", "Provider id field must not be null or blank", ErrorCategory.VALIDATION),
    NULL_USER_ID("NULL_USER_ID", "User id field must not be null or blank", ErrorCategory.VALIDATION),
    NULL_OR_BLANK_TITLE("NULL_OR_BLANK_TITLE", "Title field must not be null or blank", ErrorCategory.VALIDATION),
    PROVIDER_ALREADY_APPROVED("PROVIDER_ALREADY_APPROVED", "Provider already approved", ErrorCategory.VALIDATION),
    NULL_OR_BLANK_EMAIL("NULL_OR_BLANK_EMAIL", "Email field must be not be null or blank", ErrorCategory.VALIDATION),
    PROVIDER_ALREADY_EXISTS("PROVIDER_ALREADY_EXISTS", "Provider already exits with this id", ErrorCategory.VALIDATION),
    NULL_OR_BLANK_DESCRIPTION("NULL_OR_BLANK_DESCRIPTION", "Description field must not be null or blank", ErrorCategory.VALIDATION),
    NULL_OR_BLANK_PROFILE("NULL_OR_BLANK_PROFILE", "Profile field must not be null or blank", ErrorCategory.VALIDATION),
    ACCOUNT_NOT_APPROVED("ACCOUNT_NOT_APPROVED", "Account not verified yet please wait for confirmation", ErrorCategory.VALIDATION),
    PROVIDER_NOT_FOUND("PROVIDER_NOT_FOUND", "Provider account not found", ErrorCategory.VALIDATION);


    private final String code;
    private final String message;
    private final ErrorCategory category;

    ProviderError(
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
