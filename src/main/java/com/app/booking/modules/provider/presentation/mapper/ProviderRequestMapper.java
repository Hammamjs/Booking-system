package com.app.booking.modules.provider.presentation.mapper;

import com.app.booking.modules.provider.application.command.CreateProviderCommand;
import com.app.booking.modules.provider.presentation.dto.CreateProviderRequest;
import org.springframework.stereotype.Component;

@Component
public class ProviderMapper {
    public CreateProviderCommand toCreateCommand(CreateProviderRequest request) {
        return new CreateProviderCommand(
                request.ownerUserId(),
                request.type(),
                request.profileImage(),
                request.profileImageContentType(),
                request.title(),
                request.description(),
                request.contactEmail()
        );
    }
}
