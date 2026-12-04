package com.app.booking.modules.provider.domain.repository;

import com.app.booking.core.domain.pagination.PaginationResult;
import com.app.booking.modules.provider.domain.model.Provider;
import com.app.booking.modules.provider.domain.model.ProviderSearchQuery;

import java.util.Optional;
import java.util.UUID;

public interface ProviderRepository {
    Provider save(Provider provider);

    Optional<Provider> findById(UUID id);

    PaginationResult<Provider> findAll(ProviderSearchQuery query);

    Optional<Provider> findByOwnerUserId(UUID userId);

    void delete(UUID id);

    void deleteByOwnerUserId(UUID ownerUserId);
}
