package com.app.booking.modules.authentication.domain.model;

import java.util.UUID;

public class Credential {
    private UUID id;
    private UUID userId;
    private String passwordHash;

    protected Credential() {
    }

    public Credential(UUID userId, String passwordHash) {
        this.userId = userId;
        this.passwordHash = passwordHash;
    }


    public Credential(UUID id, UUID userId, String passwordHash) {
        this.id = id;
        this.userId = userId;
        this.passwordHash = passwordHash;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public UUID getUserId() {
        return this.userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getId() {
        return this.id;
    }
}
