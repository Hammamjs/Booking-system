package com.app.booking.modules.authentication.infrastructure.persistence.mapper;

import com.app.booking.modules.authentication.domain.model.RefreshToken;
import com.app.booking.modules.authentication.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenMapper {
    public RefreshToken toDomain(RefreshTokenJpaEntity entity) {
        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setId(entity.getId());
        refreshToken.setUserId(entity.getUserId());
        refreshToken.setExpiresAt(entity.getExpiresAt());
        refreshToken.setRevokeAt(entity.getRevokedAt());
        refreshToken.setCreatedAt(entity.getCreatedAt());

        return refreshToken;
    }

    public RefreshTokenJpaEntity toJpa(RefreshToken token) {
        RefreshTokenJpaEntity jpa = new RefreshTokenJpaEntity();

        jpa.setUserId(token.getUserId());
        jpa.setId(token.getId());
        jpa.setExpiresAt(token.getExpiresAt());
        jpa.setCreatedAt(token.getCreatedAt());
        jpa.setRevokedAt(token.getRevokedAt());

        return jpa;
    }
}
