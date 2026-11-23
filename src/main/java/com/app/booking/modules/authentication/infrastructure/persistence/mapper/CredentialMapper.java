package com.app.booking.modules.authentication.infrastructure.persistence.mapper;

import com.app.booking.modules.authentication.domain.model.Credential;
import com.app.booking.modules.authentication.domain.valueObject.CredentialId;
import com.app.booking.modules.authentication.domain.valueObject.PasswordHash;
import com.app.booking.modules.authentication.infrastructure.persistence.entity.CredentialJpaEntity;
import org.springframework.stereotype.Component;

import java.time.Clock;

@Component
public class CredentialMapper {

    private final Clock clock;

    public CredentialMapper(Clock clock) {
        this.clock = clock;
    }

    public Credential toDomain(CredentialJpaEntity entity) {
        return Credential.reconstitute(
                new CredentialId(entity.getId()),
                entity.getUserId(),
                new PasswordHash(entity.getPasswordHash()),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getPasswordChangedAt(),
                clock
        );
    }

    public CredentialJpaEntity toJpaEntity(Credential credential) {
        CredentialJpaEntity entity = new CredentialJpaEntity();

        entity.setId(credential.getId().value());
        entity.setUserId(credential.getUserId());
        entity.setPasswordHash(credential.getPasswordHash().value());
        entity.setPasswordChangedAt(credential.getPasswordChangedAt());
        entity.setUpdatedAt(credential.getUpdatedAt());
        entity.setUpdatedAt(entity.getUpdatedAt());

        return entity;
    }
}
