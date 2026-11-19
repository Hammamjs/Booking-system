package com.app.booking.modules.authentication.infrastructure.persistence.repository;

import com.app.booking.modules.authentication.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RefreshTokenJpaRepository extends JpaRepository<RefreshTokenJpaEntity, UUID> {
    List<RefreshTokenJpaEntity> findByUserId(UUID id);
}
