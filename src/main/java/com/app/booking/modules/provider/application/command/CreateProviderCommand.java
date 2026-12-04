package com.app.booking.modules.provider.application.command;

import com.app.booking.modules.provider.domain.model.Type;

public record CreateProviderCommand(
        Type type,
        byte[] profileImage,
        String profileImageContentType,
        String title,
        String description,
        String contactEmail
) {
}
