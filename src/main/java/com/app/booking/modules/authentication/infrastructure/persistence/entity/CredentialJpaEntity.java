package com.app.booking.modules.authentication.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity(name = "credentials")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CredentialJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false, name = "user_id")
    private UUID userId;

    @Column(length = 225, nullable = false, name = "password_hash")
    private String passwordHash;
}
