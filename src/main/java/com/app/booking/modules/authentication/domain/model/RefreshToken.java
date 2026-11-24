package com.app.booking.modules.authentication.domain.model;

import com.app.booking.modules.authentication.domain.exception.RefreshTokenAlreadyRevokedException;
import com.app.booking.modules.authentication.domain.exception.RefreshTokenExpiredException;
import com.app.booking.modules.authentication.domain.exception.RefreshTokenRevokedException;
import com.app.booking.modules.authentication.domain.valueObject.RefreshTokenId;
import com.app.booking.modules.authentication.domain.valueObject.TokenHash;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class RefreshToken {

    private static final Duration TOKEN_LIFETIME = Duration.ofDays(7);

    private final Instant expiresAt;
    private final UUID userId;
    private final TokenHash tokenHash;
    private final RefreshTokenId id;
    private Instant revokedAt;
    private Instant createdAt;

    private RefreshToken(
            RefreshTokenId id,
            UUID userId,
            TokenHash tokenHash,
            Instant expiresAt,
            Instant revokedAt,
            Instant createdAt
    ) {
        this.id = id;
        this.userId = Objects.requireNonNull(userId);
        this.tokenHash = tokenHash;
        this.expiresAt = Objects.requireNonNull(expiresAt);
        this.revokedAt = revokedAt;
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static RefreshToken create(
            UUID userId,
            TokenHash tokenHash,
            Clock clock
    ) {
        Instant now = Instant.now(clock);
        return new RefreshToken(
                RefreshTokenId.generate(),
                userId,
                tokenHash,
                now.plus(TOKEN_LIFETIME),
                null,
                now
        );
    }

    public static RefreshToken reconstitute(
            RefreshTokenId id,
            UUID userId,
            TokenHash tokenHash,
            Instant expiresAt,
            Instant revokedAt,
            Instant createdAt
    ) {
        return new RefreshToken(
                id,
                userId,
                tokenHash,
                expiresAt,
                revokedAt,
                createdAt
        );
    }

    public UUID getUserId() {
        return userId;
    }

    public RefreshTokenId getId() {
        return id;
    }


    public TokenHash getTokenHash() {
        return tokenHash;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public void revoke(Clock clock) {
        if (revokedAt != null) {
            throw new RefreshTokenAlreadyRevokedException();
        }

        this.revokedAt = Instant.now(clock);
    }

    public void ensureUsable(Clock clock) {
        if (revokedAt != null) {
            throw new RefreshTokenRevokedException();
        }

        if (!Instant.now(clock).isBefore(expiresAt)) {
            throw new RefreshTokenExpiredException();
        }
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
