package com.app.booking.core.domain.exception;

public enum CoreError implements ErrorCode {
    RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND", "Resource not found", ErrorCategory.NOT_FOUND),
    VALIDATION_ERROR("VALIDATION_ERROR", "validation failed", ErrorCategory.VALIDATION),
    INTERNAL_ERROR("INTERNAL_ERROR", "An unexpected error occurred", ErrorCategory.INTERNAL);

    private final String code;
    private final String message;
    private final ErrorCategory category;

    CoreError(String code, String message, ErrorCategory category) {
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
