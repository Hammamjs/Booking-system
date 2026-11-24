package com.app.booking.modules.authentication.domain.valueObject;

import com.app.booking.modules.authentication.domain.exception.EmptyTokenHashException;

public record TokenHash(String value) {
    public TokenHash {
        if (value == null || value.isBlank()) {
            throw new EmptyTokenHashException();
        }
    }
}
