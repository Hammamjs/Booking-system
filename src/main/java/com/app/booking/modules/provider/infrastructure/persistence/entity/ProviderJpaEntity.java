package com.app.booking.modules.provider.infrastructure.persistence.entity;

import com.app.booking.modules.provider.domain.model.Type;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "providers")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProviderJpaEntity {

    @Id
    private UUID id;

    @Column(name = "owner_user_id", nullable = false, unique = true)
    private UUID ownerUserId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Type type = Type.HOTEL;

    @Column(nullable = false, name = "profile_img_key")
    private String profileImgKey;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(name = "contact_email", nullable = false)
    private String contactEmail;

    @Column(name = "approved_at")
    private Instant approvedAt = null;

    @Column(updatable = false)
    private Instant createdAt;

    private Instant updatedAt;
}
