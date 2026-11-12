package com.app.booking.core.exceptions;

public enum CoreError implements ErrorCode {
    RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND", "Resource not found"),
    VALIDATION_ERROR("VALIDATION_ERROR", "validation failed"),
    INTERNAL_ERROR("INTERNAL_ERROR", "An unexpected error occurred");

    private final String code;
    private final String message;

    CoreError(String code, String message) {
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
