package com.app.booking.modules.authentication.application.port.out;

import com.app.booking.modules.authentication.domain.model.StoredToken;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

public interface TokenStore {
    void saveByTokenHash(String tokenHash, UUID userId, Duration ttl);

    void savedByUserId(StoredToken token, UUID userId, Duration ttl);

    Optional<StoredToken> findByUserId(UUID userId);

    Optional<UUID> findByTokenHash(String tokenHash);

    void deleteByTokenHash(String tokenHash);

    void deleteByUserId(UUID userId);
}