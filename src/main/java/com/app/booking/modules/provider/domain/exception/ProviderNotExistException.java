package com.app.booking.modules.provider.domain.exception;

import com.app.booking.core.domain.exception.ValidationException;

public class ProviderNotExistException extends ValidationException {
    public ProviderNotExistException() {
        super(ProviderError.PROVIDER_NOT_FOUND);
    }
}
