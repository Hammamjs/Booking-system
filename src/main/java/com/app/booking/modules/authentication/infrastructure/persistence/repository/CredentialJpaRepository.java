package com.app.booking.modules.authentication.infrastructure.persistence.repository;

import com.app.booking.modules.authentication.infrastructure.persistence.entity.CredentialJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CredentialJpaRepository extends JpaRepository<CredentialJpaEntity, UUID> {
    Optional<CredentialJpaEntity> findByUserId(UUID id);
}
