package com.app.booking.core.domain.exception;


public interface ErrorCode {
    public String getCode();

    public String getMessage();

    public ErrorCategory getCategory();
}
