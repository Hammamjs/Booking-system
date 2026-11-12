package com.app.booking.core.infrastructure.web;

import com.app.booking.core.exceptions.CoreError;
import com.app.booking.core.exceptions.ErrorCode;
import org.springframework.http.HttpStatus;

public class HttpErrorStatusMapper {
    public HttpStatus resolve(ErrorCode errorCode) {
        if (errorCode instanceof CoreError coreError) {
            return switch (coreError) {
                case RESOURCE_NOT_FOUND -> HttpStatus.NOT_FOUND;
                case VALIDATION_ERROR -> HttpStatus.UNPROCESSABLE_CONTENT;
                case INTERNAL_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
            };
        }
        return switch (errorCode.getCode()) {
            case "USER_NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "EMAIL_ALREADY_EXISTS" -> HttpStatus.CONFLICT;
            default -> HttpStatus.BAD_REQUEST;
        };
    }
}
