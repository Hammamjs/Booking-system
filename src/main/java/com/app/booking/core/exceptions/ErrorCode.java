package com.app.booking.core.exceptions;


public interface ErrorCode {
    public String getCode();

    public String getMessage();

    public ErrorCategory getCategory();
}
