package com.app.booking.core.infrastructure.redis.adapter;


import com.app.booking.core.application.port.out.CacheRepository;
import com.app.booking.core.infrastructure.cache.redis.adapter.RedisCacheAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

public class RedisCacheAdapterTest {

    private RedisTemplate<String, Object> redisTemplate;
    private CacheRepository cacheRepository;

    @BeforeEach
    void setup() {
        redisTemplate = mock(RedisTemplate.class);
        cacheRepository = new RedisCacheAdapter(redisTemplate);
    }

    @Test
    void shouldThrowWhenKeyIsNull() {
        assertThrows(IllegalArgumentException.class, () -> cacheRepository.exists(null));

        verifyNoInteractions(redisTemplate);
    }

    @Test
    void shouldThrowWhenKeyIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> cacheRepository.exists(" "));

        verifyNoInteractions(redisTemplate);
    }

    @Test
    void shouldThrowWhenValueIsNull() {
        assertThrows(NullPointerException.class, () -> cacheRepository.set("user:1", null, Duration.ofMinutes(10)));

        verifyNoInteractions(redisTemplate);
    }

    @Test
    void shouldThrowWhenTtlIsNull() {
        assertThrows(NullPointerException.class, () -> cacheRepository.set("user:1", "value", null));

        verifyNoInteractions(redisTemplate);
    }

    @Test
    void shouldThrowWhenTtlIsZero() {
        assertThrows(IllegalArgumentException.class, () -> cacheRepository.set("user:1", "value", Duration.ZERO));

        verifyNoInteractions(redisTemplate);
    }

    @Test
    void shouldThrowWhenTtlIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> cacheRepository.set("user:1", "value", Duration.ofSeconds(-1)));

        verifyNoInteractions(redisTemplate);
    }

    @Test
    void shouldThrowWhenTypeIsNull() {
        assertThrows(NullPointerException.class, () -> cacheRepository.get("user:1", null));

        verifyNoInteractions(redisTemplate);
    }


}
