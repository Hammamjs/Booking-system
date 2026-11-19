package com.app.booking.modules.authentication.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface ActivationTokenStore {
    void save(String tokenHash, UUID userId);

    Optional<UUID> findByTokenHash(String tokenHash);

    void deleteByTokenHash(String hashKey);
}
