package com.app.booking.modules.event.domain.valueObject;

import com.app.booking.modules.event.domain.exception.EventError;
import com.app.booking.modules.event.domain.exception.NullException;

import java.util.UUID;

public record EventId(UUID value) {
    public EventId {
        if (value == null) {
            throw new NullException(EventError.NULLABLE_ID);
        }
    }

    public static EventId generate() {
        return new EventId(UUID.randomUUID());
    }
}
