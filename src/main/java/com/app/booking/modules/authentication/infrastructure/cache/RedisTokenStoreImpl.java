package com.app.booking.modules.authentication.infrastructure.cache;

import com.app.booking.core.application.port.out.CacheRepository;
import com.app.booking.modules.authentication.application.port.out.TokenStore;
import com.app.booking.modules.authentication.domain.model.StoredToken;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RedisTokenStoreImpl implements TokenStore {

    private static final String PREFIX = "auth:token";

    private final CacheRepository cacheRepository;

    @Override
    public void saveByTokenHash(String tokenHash, UUID userId, Duration ttl) {
        cacheRepository.set(
                buildKey(tokenHash),
                userId,
                ttl
        );
    }

    @Override
    public void savedByUserId(StoredToken token, UUID userId, Duration ttl) {
        cacheRepository.set(
                buildKey(userId),
                token,
                ttl
        );
    }

    @Override
    public Optional<StoredToken> findByUserId(UUID userId) {
        return cacheRepository.get(buildKey(userId), StoredToken.class);
    }

    @Override
    public Optional<UUID> findByTokenHash(String tokenHash) {
        return cacheRepository.get(buildKey(tokenHash), String.class).map(UUID::fromString);
    }

    public void deleteByTokenHash(String tokenHash) {
        cacheRepository.delete(buildKey(tokenHash));
    }

    @Override
    public void deleteByUserId(UUID userId) {
        cacheRepository.delete(buildKey(userId));
    }

    private String buildKey(UUID userId) {
        return PREFIX + ":" + userId.toString();
    }

    private String buildKey(String tokenHash) {
        return PREFIX + ":" + tokenHash;
    }
}
