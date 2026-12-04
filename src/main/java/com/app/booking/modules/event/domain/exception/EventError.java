package com.app.booking.modules.event.domain.exception;

import com.app.booking.core.domain.exception.ErrorCategory;
import com.app.booking.core.domain.exception.ErrorCode;

public enum EventError implements ErrorCode {
    NULLABLE_ID("NULLABLE_ID", "Event id is null", ErrorCategory.VALIDATION),
    NULL_OR_BLANK_NAME("NULL_OR_BLANK_NAME", "Name cannot be empty or blank", ErrorCategory.VALIDATION),
    NULL_STARTS_AT("NULL_STARTS_AT", "Starts at cannot be empty", ErrorCategory.VALIDATION),
    NULL_OR_BLANK_REVENUE("NULL_OR_BLANK_REVENUE", "Revenue cannot be empty", ErrorCategory.VALIDATION),
    NULL_PRICE("NULL_PRICE", "Price cannot be null", ErrorCategory.VALIDATION),
    NEGATIVE_VALUE("NEGATIVE_VALUE", "Price cannot be negative value", ErrorCategory.VALIDATION);

    private final String code, message;
    private final ErrorCategory errorCategory;

    EventError(String code, String message, ErrorCategory errorCategory) {
        this.code = code;
        this.message = message;
        this.errorCategory = errorCategory;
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
        return errorCategory;
    }
}
