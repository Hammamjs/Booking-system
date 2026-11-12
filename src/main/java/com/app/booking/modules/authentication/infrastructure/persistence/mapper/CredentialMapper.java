package com.app.booking.modules.authentication.infrastructure.persistence.mapper;

import com.app.booking.modules.authentication.domain.model.Credential;
import com.app.booking.modules.authentication.infrastructure.persistence.entity.CredentialJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class CredentialMapper {

    public Credential toDomain(CredentialJpaEntity entity) {
        return new Credential(entity.getId(), entity.getUserId(), entity.getPasswordHash());
    }

    public CredentialJpaEntity toJpaEntity(Credential credential) {
        return new CredentialJpaEntity(credential.getId(), credential.getUserId(), credential.getPasswordHash());
    }
}
