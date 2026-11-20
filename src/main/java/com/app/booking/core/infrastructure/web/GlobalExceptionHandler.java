package com.app.booking.core.infrastructure.web;

import com.app.booking.core.exceptions.AppException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;



@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AppException.class)
    public ResponseEntity<?> handleException(AppException exceptions) {


        HttpStatus status = switch (exceptions.getErrorCode()) {
            case USER_NOT_FOUND, RESOURCE_NOT_FOUND -> HttpStatus.NOT_FOUND;

            case EMAIL_ALREADY_EXISTS -> HttpStatus.CONFLICT;

            case VALIDATION_ERROR -> HttpStatus.UNPROCESSABLE_CONTENT;

            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };

        return ResponseEntity.status(status).body(
                Map.of(
                        "timestamp",
                        Instant.now(),
                        "status",
                        status.value(),
                        "code",
                        exceptions.getErrorCode(),
                        "message",
                        exceptions.getMessage()
                )
        );
    }
}
