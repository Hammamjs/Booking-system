package com.app.booking.modules.provider.infrastructure.persistence.repository;

import com.app.booking.modules.provider.infrastructure.persistence.entity.ProviderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface ProviderJpaRepository extends
        JpaRepository<ProviderJpaEntity, UUID>, JpaSpecificationExecutor<ProviderJpaEntity> {
    Optional<ProviderJpaEntity> findByOwnerUserId(UUID id);

    void deleteByOwnerUserId(UUID ownerUserId);
}
