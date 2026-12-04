package com.app.booking.modules.provider.presentation.dto;

public record UpdateProviderRequest(
        String contactEmail,

        String title,

        String description,

        byte[] content,

        String contentType
) {
}
