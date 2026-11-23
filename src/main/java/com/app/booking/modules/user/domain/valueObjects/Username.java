package com.app.booking.modules.user.domain.valueObjects;

import com.app.booking.modules.user.domain.exception.EmptyUsernameException;
import com.app.booking.modules.user.domain.exception.UsernameConstraintException;

public record Username(String value) {
    public Username {
        if (value == null || value.isBlank()) {
            throw new EmptyUsernameException();
        }

        if (value.length() < 3 || value.length() > 30) {
            throw new UsernameConstraintException();
        }
    }
}
