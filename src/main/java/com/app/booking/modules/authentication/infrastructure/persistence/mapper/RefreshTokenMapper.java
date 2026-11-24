package com.app.booking.modules.authentication.infrastructure.persistence.mapper;

import com.app.booking.modules.authentication.domain.model.RefreshToken;
import com.app.booking.modules.authentication.domain.valueObject.RefreshTokenId;
import com.app.booking.modules.authentication.domain.valueObject.TokenHash;
import com.app.booking.modules.authentication.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;

@Component
@RequiredArgsConstructor
public class RefreshTokenMapper {
    private final Clock clock;

    public RefreshToken toDomain(RefreshTokenJpaEntity entity) {
        return RefreshToken.reconstitute(
                new RefreshTokenId(entity.getId()),
                entity.getUserId(),
                new TokenHash(entity.getTokenHash()),
                entity.getExpiresAt(),
                entity.getRevokedAt(),
                entity.getCreatedAt()

        );
    }

    public RefreshTokenJpaEntity toJpa(RefreshToken token) {
        RefreshTokenJpaEntity jpa = new RefreshTokenJpaEntity();

        jpa.setUserId(token.getUserId());
        jpa.setId(token.getId().value());
        jpa.setTokenHash(token.getTokenHash().value());
        jpa.setExpiresAt(token.getExpiresAt());
        jpa.setCreatedAt(token.getCreatedAt());
        jpa.setRevokedAt(token.getRevokedAt());

        return jpa;
    }
}
