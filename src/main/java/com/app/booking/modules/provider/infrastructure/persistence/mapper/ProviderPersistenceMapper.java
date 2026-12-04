package com.app.booking.modules.provider.infrastructure.persistence.mapper;

import com.app.booking.modules.provider.domain.model.Provider;
import com.app.booking.modules.provider.domain.valueObject.ProviderId;
import com.app.booking.modules.provider.domain.valueObject.UserId;
import com.app.booking.modules.provider.infrastructure.persistence.entity.ProviderJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class ProviderPersistenceMapper {
    public Provider toDomain(ProviderJpaEntity entity) {
        return Provider.reconstitute(
                new ProviderId(entity.getId()),
                new UserId(entity.getOwnerUserId()),
                entity.getType(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getContactEmail(),
                entity.getProfileImgKey(),
                entity.getCreatedAt(),
                entity.getApprovedAt(),
                entity.getUpdatedAt()
        );
    }

    public ProviderJpaEntity toJpa(Provider provider) {
        return new ProviderJpaEntity(
                provider.getId().value(),
                provider.getOwnerUserId().value(),
                provider.getType(),
                provider.getProfileImgKey(),
                provider.getTitle(),
                provider.getDescription(),
                provider.getContactEmail(),
                provider.getApprovedAt(),
                provider.getCreatedAt(),
                provider.getUpdatedAt()
        );
    }
}
