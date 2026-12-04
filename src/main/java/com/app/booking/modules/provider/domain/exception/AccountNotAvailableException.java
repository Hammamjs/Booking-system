package com.app.booking.modules.provider.domain.exception;

import com.app.booking.core.domain.exception.ValidationException;

public class AccountNotAvailableException extends ValidationException {
    public AccountNotAvailableException() {
        super(ProviderError.ACCOUNT_NOT_APPROVED);
    }
}
