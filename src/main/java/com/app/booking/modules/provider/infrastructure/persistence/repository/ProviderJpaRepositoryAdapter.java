package com.app.booking.modules.provider.infrastructure.persistence.repository;

import com.app.booking.modules.provider.domain.model.Provider;
import com.app.booking.modules.provider.domain.repository.ProviderRepository;
import com.app.booking.modules.provider.infrastructure.persistence.entity.ProviderJpaEntity;
import com.app.booking.modules.provider.infrastructure.persistence.mapper.ProviderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ProviderJpaRepositoryImpl implements ProviderRepository {

    private final ProviderMapper mapper;
    private final ProviderJpaRepository repository;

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
}
