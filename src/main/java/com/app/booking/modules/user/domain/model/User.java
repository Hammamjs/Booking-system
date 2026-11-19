package com.app.booking.modules.user.domain.model;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;


public class User {
    private UUID id;

    private String username;

    private String email;

    private Role role = Role.USER;

    private boolean isDeleted = false;

    private boolean isEmailVerified;
    private Date emailVerifiedAt;

    private Instant deletedAt;

    private Date createdAt;


    private Date updatedAt;

    public String getUsername(String name) {
        return this.username;
    }

    public UUID getId() {
        return this.id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }

    public boolean getEmailVerified() {
        return this.isEmailVerified;
    }

    public void setEmailVerified(boolean isVerified) {
        this.isEmailVerified = isVerified;
    }

    public Date getEmailVerifiedAt() {
        return emailVerifiedAt;
    }

    public void setEmailVerifiedAt(Date verifiedAt) {
        this.emailVerifiedAt = verifiedAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

}
