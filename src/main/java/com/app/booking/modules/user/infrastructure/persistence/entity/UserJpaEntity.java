package com.app.booking.modules.user.infrastructure.persistence.entity;

import com.app.booking.modules.user.domain.model.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_users_email",
                columnNames = "email"
        ),
})
public class UserJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String username;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(nullable = false, length = 32)
    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    @Column(nullable = false)
    private boolean isDeleted = false;

    @Column(name = "is_email_verified", nullable = false)
    private boolean isEmailVerified = false;

    @Column(nullable = true)
    private Instant emailVerifiedAt;

    @Column()
    private Instant deletedAt;

    @CreationTimestamp()
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false, length = 30)
    private Instant updatedAt;


    public UserJpaEntity() {
    }
}
