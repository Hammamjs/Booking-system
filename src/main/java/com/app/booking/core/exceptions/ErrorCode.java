package com.app.booking.core.exceptions;



public enum ErrorCode {
    RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND", "Resource not found"),
    USER_NOT_FOUND("USER_NOT_FOUND", "User not found"),
    EMAIL_ALREADY_EXISTS("EMAIL_ALREADY_EXISTS", "Email already exists"),
    VALIDATION_ERROR("VALIDATION_ERROR", "validation failed"),
    INTERNAL_ERROR("INTERNAL_ERROR", "An unexpected error occurred"),

    PAYMENT_NOT_FOUND("PAYMENT_NOT_FOUND", "Payment not found");


    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

}
