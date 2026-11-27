package com.app.booking.modules.authentication.domain.repository;

import com.app.booking.modules.authentication.domain.model.RefreshToken;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    Optional<RefreshToken> findByTokenHashForUpdate(String tokenHash);

    List<RefreshToken> findByUserId(UUID userId);

    RefreshToken save(RefreshToken refreshToken);
}
