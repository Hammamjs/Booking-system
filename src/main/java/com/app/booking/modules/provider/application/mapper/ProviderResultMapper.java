package com.app.booking.modules.provider.application.mapper;

import com.app.booking.core.application.port.out.GarageUrl;
import com.app.booking.modules.provider.application.result.ProviderResult;
import com.app.booking.modules.provider.domain.model.Provider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProviderResultMapper {

    private final GarageUrl garageUrl;

    public ProviderResult toResult(Provider provider) {
        String imgUrl = provider.getProfileImgKey() != null ?
                garageUrl.generateUrl(provider.getProfileImgKey())
                : null;

        return new ProviderResult(
                provider.getId().value(),
                provider.getOwnerUserId().value(),
                provider.getTitle(),
                provider.getDescription(),
                imgUrl,
                provider.getContactEmail(),
                provider.getApprovedAt(),
                provider.getCreatedAt(),
                provider.getUpdatedAt()
        );
    }

}
