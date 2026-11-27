package com.app.booking.modules.authentication.infrastructure.persistence.repository;

import com.app.booking.modules.authentication.domain.model.RefreshToken;
import com.app.booking.modules.authentication.domain.repository.RefreshTokenRepository;
import com.app.booking.modules.authentication.infrastructure.persistence.mapper.RefreshTokenMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Repository
@RequiredArgsConstructor
public class RefreshTokenJpaImpl implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository repository;
    private final RefreshTokenMapper mapper;

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return repository.findByTokenHash(tokenHash).map(mapper::toDomain);
    }

    @Override
    public List<RefreshToken> findByUserId(UUID userId) {
        return repository.findByUserId(userId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        var newEntity = repository.save(mapper.toJpa(refreshToken));
        return mapper.toDomain(newEntity);
    }

    @Override
    public Optional<RefreshToken> findByTokenHashForUpdate(String tokenHash) {
        return repository.findByTokenHashForUpdate(tokenHash).map(mapper::toDomain);
    }
}
