package com.app.booking.modules.provider.domain.exception;

import com.app.booking.core.domain.exception.ValidationException;

public class ProviderAlreadyApprovedException extends ValidationException {
    public ProviderAlreadyApprovedException() {
        super(ProviderError.ACCOUNT_NOT_APPROVED);
    }
}
