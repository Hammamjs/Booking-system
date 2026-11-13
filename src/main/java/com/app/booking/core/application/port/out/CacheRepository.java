package com.app.booking.core.application.port.out;

import java.time.Duration;
import java.util.Optional;

public interface CacheRepository {
    void set(String key, Object value, Duration ttl);

    <T> Optional<T> get(String key, Class<T> type);

    void delete(String key);

    boolean exists(String key);
}
