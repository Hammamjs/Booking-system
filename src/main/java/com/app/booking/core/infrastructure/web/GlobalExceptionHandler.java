package com.app.booking.core.infrastructure.web;

import com.app.booking.core.domain.exception.AppException;
import com.app.booking.core.domain.exception.ErrorCode;
import com.app.booking.core.infrastructure.web.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {
    private final HttpErrorStatusMapper statusMapper;

    @ExceptionHandler(AppException.class)
    public ResponseEntity<?> handleException(AppException exceptions) {

        ErrorCode errorCode = exceptions.getErrorCode();

        HttpStatus status = statusMapper.toHttpStatus(errorCode.getCategory());

        ApiResponse<Void> response = ApiResponse.error(
                errorCode.getCode(),
                exceptions.getMessage()
        );

        return ResponseEntity.status(status).body(response);
    }
}
