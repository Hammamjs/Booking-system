package com.app.booking.modules.authentication.domain.exception;

import com.app.booking.core.domain.exception.AppException;

public class CredentialIdException extends AppException {
    public CredentialIdException() {
        super(AuthenticationError.REQUIRED_CREDENTIAL_ID);
    }
}
