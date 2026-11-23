package com.app.booking.modules.authentication.domain.valueObject;

import com.app.booking.modules.authentication.domain.exception.PasswordHashException;

public record PasswordHash(String value) {
    public PasswordHash {
        if (value == null || value.isBlank()) {
            throw new PasswordHashException();
        }
        value = value.trim();
    }
}
