package com.app.booking.modules.provider.domain.exception;

import com.app.booking.core.domain.exception.BusinessException;

public class ProviderAlreadyExistsException extends BusinessException {
    public ProviderAlreadyExistsException() {
        super(ProviderError.PROVIDER_ALREADY_EXISTS);
    }
}
