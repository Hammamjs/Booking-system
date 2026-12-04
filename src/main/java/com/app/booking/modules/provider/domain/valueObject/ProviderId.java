package com.app.booking.modules.provider.domain.valueObject;

import com.app.booking.modules.provider.domain.exception.InvalidValueException;
import com.app.booking.modules.provider.domain.exception.ProviderError;

import java.util.UUID;

public record ProviderId(UUID value) {
    public ProviderId {
        if (value == null) {
            throw new InvalidValueException(ProviderError.NULL_PROVIDER_ID);
        }
    }

    public static ProviderId generate() {
        return new ProviderId(UUID.randomUUID());
    }
}
