package com.app.booking.core.infrastructure.web;

import com.app.booking.core.domain.exception.AppException;
import com.app.booking.core.domain.exception.ErrorCode;
import com.app.booking.core.infrastructure.web.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException exception) {
        String errors = java.util.stream.Stream.concat(
                exception
                        .getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .map(DefaultMessageSourceResolvable::getDefaultMessage)
                ,
                exception.getGlobalErrors().stream().map(DefaultMessageSourceResolvable::getDefaultMessage)
        ).collect(Collectors.joining(", "));

        ApiResponse<Void> response = ApiResponse.error("VALIDATION_ERROR", errors);

        return ResponseEntity.badRequest().body(response);
    }
}
