package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.CoreError;
import com.app.booking.core.domain.exception.ResourceNotFoundException;

public class CredentialNotFoundException extends ResourceNotFoundException {
    public CredentialNotFoundException() {
        super(CoreError.RESOURCE_NOT_FOUND);
    }
}
