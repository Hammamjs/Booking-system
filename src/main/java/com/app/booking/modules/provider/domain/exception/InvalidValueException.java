package com.app.booking.modules.provider.domain.exception;

import com.app.booking.core.domain.exception.ValidationException;

public class NullOrBlankException extends ValidationException {
    public NullOrBlankException(ProviderError error) {
        super(error);
    }
}
