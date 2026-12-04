package com.app.booking.modules.provider.application.command;

public record UpdateProviderCommand(
        String contactEmail,
        String title,
        String description,
        byte[] content,
        String contentType
) {
}
