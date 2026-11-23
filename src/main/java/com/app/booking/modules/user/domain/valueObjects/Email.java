package com.app.booking.modules.user.domain.valueObjects;

import com.app.booking.modules.user.domain.exception.EmptyEmailException;
import com.app.booking.modules.user.domain.exception.InvalidEmailException;

public record Email(String value) {
    public Email {
        if (value == null || value.isBlank()) {
            throw new EmptyEmailException();
        }

        value = value.trim();

        if (!value.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new InvalidEmailException();
        }
    }
}
