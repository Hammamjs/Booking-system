package com.app.booking.modules.provider.domain.valueObject;

import com.app.booking.modules.provider.domain.exception.InvalidValueException;
import com.app.booking.modules.provider.domain.exception.ProviderError;

import java.util.UUID;

public record UserId(UUID value) {
    public UserId {
        if (value == null) {
            throw new InvalidValueException(ProviderError.NULL_USER_ID);
        }
    }
}
