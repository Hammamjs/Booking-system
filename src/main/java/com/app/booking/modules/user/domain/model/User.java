package com.app.booking.modules.user.domain.model;

import com.app.booking.modules.user.api.enums.Role;
import com.app.booking.modules.user.api.exception.EmailNotVerifiedException;
import com.app.booking.modules.user.domain.exception.DeleteUserException;
import com.app.booking.modules.user.domain.exception.EmailAlreadyVerifiedException;
import com.app.booking.modules.user.domain.valueObjects.Email;
import com.app.booking.modules.user.domain.valueObjects.UserId;
import com.app.booking.modules.user.domain.valueObjects.Username;

import java.time.Instant;
import java.util.Objects;


public class User {
    private UserId id;

    private Username username;

    private Email email;

    private Role role = Role.USER;

    private boolean deleted;

    private boolean emailVerified;
    private Instant emailVerifiedAt;

    private Instant deletedAt;

    private Instant createdAt;


    private Instant updatedAt;

    private User(UserId id, Username username, Email email, Role role, Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.username = Objects.requireNonNull(username);
        this.email = Objects.requireNonNull(email);
        this.role = Objects.requireNonNull(role);

        this.deleted = false;
        this.emailVerified = false;


        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = createdAt;
    }

    private User(
            UserId id,
            Username username,
            Email email,
            Role role,
            boolean deleted,
            boolean emailVerified,
            Instant emailVerifiedAt,
            Instant deletedAt,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.deleted = deleted;
        this.emailVerified = emailVerified;
        this.emailVerifiedAt = emailVerifiedAt;
        this.deletedAt = deletedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }


    public static User create(Username username, Email email, Role role) {
        Instant now = Instant.now();
        return new User(
                UserId.generate(),
                username,
                email,
                role,
                now
        );
    }

    public static User reconstitute(
            UserId id,
            Username username,
            Email email,
            Role role,
            boolean deleted,
            boolean emailVerified,
            Instant emailVerifiedAt,
            Instant deletedAt,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new User(id, username, email, role, deleted, emailVerified, emailVerifiedAt, deletedAt, createdAt, updatedAt);
    }

    public Username getUsername(String name) {
        return this.username;
    }

    public UserId getId() {
        return this.id;
    }

    public void setId(UserId id) {
        Objects.requireNonNull(id);
        this.id = id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Username getUsername() {
        return username;
    }

    public void changeUsername(Username username) {
        Objects.requireNonNull(username);
        ensureNotDeleted();

        if (!emailVerified) {
            throw new EmailNotVerifiedException();
        }

        this.username = username;
        this.updatedAt = Instant.now();

    }

    public Email getEmail() {
        return email;
    }

    public void setEmail(Email email) {
        ensureNotDeleted();

        Objects.requireNonNull(email);

        this.email = email;
        this.emailVerified = false;
        this.emailVerifiedAt = null;

        this.updatedAt = Instant.now();
    }

    public Role getRole() {
        return role;
    }

    public boolean deleted() {
        return deleted;
    }

    public boolean getEmailVerified() {
        return this.emailVerified;
    }

    public void verifyEmail() {
        ensureNotDeleted();

        if (emailVerified) {
            throw new EmailAlreadyVerifiedException();
        }

        Instant now = Instant.now();

        this.emailVerified = true;
        this.emailVerifiedAt = now;
        this.updatedAt = now;
    }

    public Instant getEmailVerifiedAt() {
        return emailVerifiedAt;
    }

    public void changeRole(Role role) {
        ensureNotDeleted();

        this.role = Objects.requireNonNull(role);
        this.updatedAt = Instant.now();
    }

    public void delete() {
        ensureNotDeleted();

        this.deleted = true;
        this.deletedAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    private void ensureNotDeleted() {
        if (deleted) {
            throw new DeleteUserException();
        }
    }

}
