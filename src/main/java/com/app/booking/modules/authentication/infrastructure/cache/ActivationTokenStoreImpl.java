package com.app.booking.modules.authentication.infrastructure.cache;

import com.app.booking.core.application.port.out.CacheRepository;
import com.app.booking.modules.authentication.application.port.out.ActivationTokenStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ActivationTokenStoreImpl implements ActivationTokenStore {

    private static final String PREFIX = "auth:activation";
    private static final Duration TTL = Duration.ofHours(24);

    private final CacheRepository cacheRepository;

    @Override
    public void save(String tokenHash, UUID userId) {
        cacheRepository.set(
                PREFIX + tokenHash,
                userId.toString(),
                TTL
        );
    }

    @Override
    public Optional<UUID> findByTokenHash(String tokenHash) {
        return cacheRepository.get(PREFIX + tokenHash, String.class).map(UUID::fromString);
    }

    @Override
    public void deleteByTokenHash(String hashKey) {
        cacheRepository.delete(PREFIX + hashKey);
    }
}
