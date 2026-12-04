package com.app.booking.modules.provider.infrastructure.persistence.repository;

import com.app.booking.core.domain.pagination.PaginationResult;
import com.app.booking.core.infrastructure.persistence.mapper.JpaPaginationMapper;
import com.app.booking.modules.provider.domain.model.Provider;
import com.app.booking.modules.provider.domain.model.ProviderSearchQuery;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import com.app.booking.modules.provider.infrastructure.persistence.entity.ProviderJpaEntity;
import com.app.booking.modules.provider.infrastructure.persistence.mapper.ProviderPersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ProviderJpaRepositoryAdapter implements ProviderRepository {

    private static final Map<String, String> ALLOWED_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "updatedAt", "updatedAt",
            "title", "title",
            "contactEmail", "contactEmail",
            "approvedAt", "approvedAt"
    );
    private final ProviderPersistenceMapper mapper;
    private final ProviderJpaRepository repository;

    @Override
    public PaginationResult<Provider> findAll(ProviderSearchQuery query) {
        var specification = ProviderSpecification.search(query.criteria());
        var pageable = JpaPaginationMapper.toPageable(query.pagination(), ALLOWED_SORT_FIELDS);
        var result = repository.findAll(specification, pageable);
        return JpaPaginationMapper.toResult(result, mapper::toDomain);
    }

    @Override
    public Provider save(Provider provider) {
        ProviderJpaEntity entity = repository.save(mapper.toJpa(provider));
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<Provider> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Provider> findByOwnerUserId(UUID userId) {
        return repository.findByOwnerUserId(userId).map(mapper::toDomain);
    }

    @Override
    public void delete(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public void deleteByOwnerUserId(UUID ownerUserId) {
        repository.deleteByOwnerUserId(ownerUserId);
    }
}
