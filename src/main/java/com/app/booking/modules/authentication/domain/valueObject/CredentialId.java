package com.app.booking.modules.authentication.domain.valueObject;

import com.app.booking.modules.authentication.domain.exception.CredentialIdException;

import java.util.UUID;

public record CredentialId(UUID value) {
    public CredentialId {
        if (value == null) {
            throw new CredentialIdException();
        }
    }

    public static CredentialId generate() {
        return new CredentialId(UUID.randomUUID());
    }
}
