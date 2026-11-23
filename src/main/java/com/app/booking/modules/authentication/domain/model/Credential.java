package com.app.booking.modules.authentication.domain.model;

import com.app.booking.modules.authentication.domain.exception.PasswordChangedTooSoonException;
import com.app.booking.modules.authentication.domain.valueObject.CredentialId;
import com.app.booking.modules.authentication.domain.valueObject.PasswordHash;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Credential {

    private static final Duration PASSWORD_CHANGE_INTERVAL = Duration.ofMinutes(15);

    private final CredentialId id;
    private final UUID userId;
    private final Instant createdAt;
    private final Clock clock;
    private PasswordHash passwordHash;
    private Instant passwordChangedAt;
    private Instant updatedAt;


    private Credential(
            CredentialId id,
            UUID userId,
            PasswordHash passwordHash,
            Instant createdAt,
            Instant updatedAt,
            Instant passwordChangedAt,
            Clock clock
    ) {

        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull((updatedAt));
        this.passwordChangedAt = Objects.requireNonNull((passwordChangedAt));
        this.clock = clock;
    }

    public static Credential create(UUID userId, PasswordHash passwordHash, Clock clock) {
        Instant now = Instant.now(clock);
        return new Credential(CredentialId.generate(), userId, passwordHash, now, now, now, clock);
    }

    public static Credential reconstitute(CredentialId id, UUID userId, PasswordHash passwordHash, Instant createdAt, Instant updatedAt, Instant passwordChangedAt, Clock clock) {
        return new Credential(id, userId, passwordHash, createdAt, updatedAt, passwordChangedAt, clock);
    }


    public PasswordHash getPasswordHash() {
        return passwordHash;
    }

    public void changePassword(PasswordHash passwordHash) {
        Objects.requireNonNull(passwordHash);

        Instant now = Instant.now(clock);

        ensurePasswordChangeAllowed(now);


        this.passwordHash = passwordHash;
        this.updatedAt = now;
        this.passwordChangedAt = now;
    }

    // Getters

    public UUID getUserId() {
        return userId;
    }

    public CredentialId getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPasswordChangedAt() {
        return passwordChangedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    private void ensurePasswordChangeAllowed(Instant now) {
        if (passwordChangedAt != null && now.isBefore(passwordChangedAt.plus(PASSWORD_CHANGE_INTERVAL))) {
            throw new PasswordChangedTooSoonException();
        }
    }
}
