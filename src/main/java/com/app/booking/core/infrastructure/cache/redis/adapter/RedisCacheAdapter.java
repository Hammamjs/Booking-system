package com.app.booking.core.infrastructure.cache.redis.adapter;

import com.app.booking.core.application.port.out.CacheRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RedisCacheAdapter implements CacheRepository {
    private final RedisTemplate<String, Object> redisTemplate;


    @Override
    public void set(String key, Object value, Duration ttl) {
        validateCacheKey(key);

        Objects.requireNonNull(value, "Cache value must be not null");
        Objects.requireNonNull(ttl, "Cache TTL must not be null");

        if (ttl.isZero() || ttl.isNegative()) {
            throw new IllegalArgumentException("Cache TTL must be positive");
        }

        redisTemplate.opsForValue().set(key, value, ttl);
    }

    @Override
    public <T> Optional<T> get(String key, Class<T> type) {
        validateCacheKey(key);

        Objects.requireNonNull(type, "Cache must not be null");
        
        Object value = redisTemplate.opsForValue().get(key);

        if (value == null) {
            return Optional.empty();
        }

        return Optional.of(type.cast(value));
    }

    @Override
    public boolean exists(String key) {
        validateCacheKey(key);
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    @Override
    public void delete(String key) {
        validateCacheKey(key);
        redisTemplate.delete(key);
    }

    private void validateCacheKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Cache key must not be null or blank");
        }
    }
}
