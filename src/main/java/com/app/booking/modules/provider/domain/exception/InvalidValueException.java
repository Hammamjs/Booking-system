package com.app.booking.modules.provider.domain.exception;

import com.app.booking.core.domain.exception.ValidationException;

public class InvalidValueException extends ValidationException {
    public InvalidValueException(ProviderError error) {
        super(error);
    }
}
