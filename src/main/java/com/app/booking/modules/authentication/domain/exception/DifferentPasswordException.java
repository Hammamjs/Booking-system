package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.ResourceNotFoundException;

public class DifferentPasswordException extends ResourceNotFoundException {
    public DifferentPasswordException() {
        super(AuthenticationError.REPEAT_CURRENT_PASSWORD);
    }
}
