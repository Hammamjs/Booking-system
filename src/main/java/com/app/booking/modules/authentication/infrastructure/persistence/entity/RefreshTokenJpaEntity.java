package com.app.booking.modules.authentication.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity()
@Table(
        name = "refresh_token",
        indexes = {
                @Index(name = "idx_refresh_token_user_id", columnList = "user_id")
        }
)
public class RefreshTokenJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column(nullable = false)
    UUID userId;

    @Column(nullable = false)
    Instant expiresAt;

    Instant revokedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    Instant createdAt;
}
