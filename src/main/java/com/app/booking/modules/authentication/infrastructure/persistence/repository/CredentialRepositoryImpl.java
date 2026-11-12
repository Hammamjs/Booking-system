package com.app.booking.modules.authentication.infrastructure.persistence.repository;

import com.app.booking.modules.authentication.domain.model.Credential;
import com.app.booking.modules.authentication.domain.repository.CredentialRepository;
import com.app.booking.modules.authentication.infrastructure.persistence.entity.CredentialJpaEntity;
import com.app.booking.modules.authentication.infrastructure.persistence.mapper.CredentialMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CredentialRepositoryImpl implements CredentialRepository {

    private final CredentialJpaRepository repository;
    private final CredentialMapper mapper;

    @Override
    public Optional<Credential> findByUserId(UUID id) {
        return this.repository.findByUserId(id).map(mapper::toDomain);
    }

    @Override
    public Credential save(Credential credential) {
        CredentialJpaEntity entity = repository.save(mapper.toJpaEntity(credential));
        return mapper.toDomain(entity);
    }
}
